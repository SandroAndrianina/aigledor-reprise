/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  affichage.DonneesExport
 *  affichage.TableauRecherche
 *  bean.CGenUtil
 *  bean.ClassMAPTable
 *  bean.ListeColonneTable
 *  com.google.gson.Gson
 *  com.itextpdf.text.DocListener
 *  com.itextpdf.text.Document
 *  com.itextpdf.text.PageSize
 *  com.itextpdf.text.html.simpleparser.HTMLWorker
 *  com.itextpdf.text.pdf.PdfWriter
 *  javax.servlet.ServletException
 *  javax.servlet.ServletOutputStream
 *  javax.servlet.annotation.WebServlet
 *  javax.servlet.http.HttpServlet
 *  javax.servlet.http.HttpServletRequest
 *  javax.servlet.http.HttpServletResponse
 *  javax.servlet.http.HttpSession
 *  org.apache.commons.lang3.StringEscapeUtils
 *  org.apache.poi.ss.usermodel.Cell
 *  org.apache.poi.ss.usermodel.CellStyle
 *  org.apache.poi.ss.usermodel.Font
 *  org.apache.poi.ss.usermodel.Row
 *  org.apache.poi.ss.usermodel.Sheet
 *  org.apache.poi.ss.usermodel.Workbook
 *  org.apache.poi.ss.util.WorkbookUtil
 *  org.apache.poi.xssf.streaming.SXSSFWorkbook
 *  org.apache.poi.xssf.usermodel.XSSFSheet
 *  org.apache.poi.xssf.usermodel.XSSFWorkbook
 *  utilitaire.UtilDB
 *  utilitaire.Utilitaire
 */
package web.servlet;

import affichage.DonneesExport;
import affichage.TableauRecherche;
import bean.CGenUtil;
import bean.ClassMAPTable;
import bean.ListeColonneTable;
import com.google.gson.Gson;
import com.itextpdf.text.DocListener;
import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.html.simpleparser.HTMLWorker;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import utilitaire.UtilDB;
import utilitaire.Utilitaire;
import web.servlet.UtilitaireFormat;

@WebServlet(name="ServletDownload", urlPatterns={"/download"})
public class ServletDownload
extends HttpServlet {
    private static final Pattern FORMAT_DATE_TEXTE = Pattern.compile("\\d{2}/\\d{2}/\\d{4}");
    private static final int LIGNES_EN_MEMOIRE = 200;
    private static final int PREFETCH_EXPORT = 1000;

    private static int changerPrefetch(Connection connexion, int valeur) {
        try {
            Class<?> classeOracle = Class.forName("oracle.jdbc.OracleConnection");
            if (connexion != null && connexion.isWrapperFor(classeOracle)) {
                Object oracle = connexion.unwrap(classeOracle);
                int ancienne = (Integer)classeOracle.getMethod("getDefaultRowPrefetch", new Class[0]).invoke(oracle, new Object[0]);
                classeOracle.getMethod("setDefaultRowPrefetch", Integer.TYPE).invoke(oracle, valeur);
                return ancienne;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return -1;
    }

    private static void fermerConnexion(Connection connexion, int prefetchOrigine) throws SQLException {
        if (connexion == null) {
            return;
        }
        if (prefetchOrigine > 0) {
            ServletDownload.changerPrefetch(connexion, prefetchOrigine);
        }
        connexion.close();
    }

    private String normalizeDateStringForExcel(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (!FORMAT_DATE_TEXTE.matcher(trimmed).matches()) {
            return value;
        }
        SimpleDateFormat in = new SimpleDateFormat("dd/MM/yyyy");
        in.setLenient(false);
        SimpleDateFormat out = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date parsed = in.parse(trimmed);
            return out.format(parsed);
        }
        catch (Exception e) {
            return value;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void doPost(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException {
        block63: {
            this.processRequest(arg0, arg1);
            try (ServletOutputStream os = arg1.getOutputStream();){
                ClassMAPTable[] c;
                DonneesExport donneesPage;
                Field[] fields;
                ClassMAPTable o;
                String libColExcelParam;
                Gson gson2;
                String colExcelParam;
                String ext = arg0.getParameter("ext");
                if (ext == null || ext.trim().isEmpty()) {
                    ext = "csv";
                }
                if ("xls".equalsIgnoreCase(ext)) {
                    return;
                }
                System.out.println("****** ext " + ext);
                String awhere = arg0.getParameter("awhere");
                if (awhere == null) {
                    awhere = "";
                } else {
                    System.out.println("================Tonga ato ilay awhere");
                    System.out.println("awhere = " + awhere);
                }
                arg1.setContentType("text/plain");
                SimpleDateFormat fd = new SimpleDateFormat("yyyy-MM-dd");
                String d = fd.format(new Date());
                String titre = arg0.getParameter("titre");
                if ((titre == null || titre.trim().isEmpty() || "null".equalsIgnoreCase(titre.trim())) && ((titre = arg0.getParameter("nomTable")) == null || titre.trim().isEmpty() || "null".equalsIgnoreCase(titre.trim()))) {
                    titre = "export";
                }
                titre = titre.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
                String fileName = titre + "-" + d + "." + ext;
                arg1.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
                os = arg1.getOutputStream();
                System.out.println("" + fileName);
                String type = arg0.getParameter("donnee");
                if (type == null) {
                    type = arg0.getParameter("type");
                }
                if (type == null) {
                    type = "0";
                }
                String logo = this.getServletContext().getRealPath(File.separator + "assets" + File.separator + "img" + File.separator + "logo.png");
                if (type.compareTo("0") == 0) {
                    System.out.println("0 : ");
                    String htmlStringBasPage = "";
                    if (arg0.getParameter("recap") != null && arg0.getParameter("nombreEncours") != null) {
                        int nombre = Utilitaire.stringToInt((String)arg0.getParameter("nombreEncours"));
                        double montant = Utilitaire.stringToDouble((String)arg0.getParameter("recap"));
                        htmlStringBasPage = UtilitaireFormat.generateBasPage(nombre, montant);
                    }
                    if (ext.compareToIgnoreCase("pdf") == 0) {
                        boolean estPaysage = false;
                        if ("1".equals(arg0.getParameter("landscape"))) {
                            estPaysage = true;
                        }
                        arg1.setContentType("application/pdf");
                        arg1.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
                        String htmlStringEntete = UtilitaireFormat.generateEntete(titre, logo);
                        String tableContent = arg0.getParameter("table");
                        if (tableContent != null) {
                            htmlStringEntete = htmlStringEntete + tableContent.replace('*', '\"').replaceAll("\u00a0", " ");
                        }
                        String fullHtml = htmlStringEntete + htmlStringBasPage + "</body></html>";
                        fullHtml = fullHtml.replaceAll("(?is)<style.*?>.*?</style>", "");
                        Document document = null;
                        document = estPaysage ? new Document(PageSize.A4.rotate(), 20.0f, 20.0f, 20.0f, 20.0f) : new Document(PageSize.A4, 20.0f, 20.0f, 20.0f, 20.0f);
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        try {
                            PdfWriter.getInstance((Document)document, (OutputStream)baos);
                            document.open();
                            HTMLWorker htmlWorker = new HTMLWorker((DocListener)document);
                            htmlWorker.parse((Reader)new StringReader(fullHtml));
                            document.close();
                        }
                        catch (Exception e) {
                            e.printStackTrace();
                        }
                        System.out.println("PDF Created!");
                        arg1.setContentLength(baos.size());
                        baos.writeTo((OutputStream)os);
                        os.flush();
                    } else if (ext.compareToIgnoreCase("csv") == 0) {
                        arg1.setContentType("text/csv; charset=UTF-8");
                        String donnee = arg0.getParameter(ext);
                        if (donnee != null) {
                            os.write(donnee.replace('*', '\"').replaceAll("\u00a0", " ").getBytes());
                        }
                    } else if (ext.compareToIgnoreCase("xml") == 0) {
                        arg1.setContentType("text/xml; charset=UTF-8");
                        String donnee = arg0.getParameter(ext);
                        if (donnee != null) {
                            if ((donnee = donnee.replace('*', '\"').replaceAll("\u00a0", " ")).startsWith("null")) {
                                donnee = donnee.substring(4).trim();
                            }
                            if (donnee.trim().isEmpty()) {
                                donnee = "<?xml version=\"1.0\" encoding=\"UTF-8\"?> \r\n <tableau></tableau>\r\n";
                            }
                            os.write(donnee.getBytes("UTF-8"));
                        }
                    } else {
                        String donnee = arg0.getParameter(ext);
                        if (donnee != null) {
                            os.write(donnee.replace('*', '\"').replaceAll("\u00a0", " ").getBytes());
                        }
                    }
                    os.flush();
                    break block63;
                }
                if (type.compareTo("1") != 0) break block63;
                System.out.println("1 : ");
                String enteteParam = arg0.getParameter("entete");
                String enteteLibelleParam = arg0.getParameter("entetelibelle");
                String[] entete = null;
                String[] entetelibelle = null;
                if (enteteParam != null && !enteteParam.trim().isEmpty()) {
                    entete = Utilitaire.split((String)enteteParam, (String)";");
                }
                if (enteteLibelleParam != null && !enteteLibelleParam.trim().isEmpty()) {
                    entetelibelle = Utilitaire.split((String)enteteLibelleParam, (String)";");
                }
                if (!(entete != null && entete.length != 0 || (colExcelParam = arg0.getParameter("colonneExcel")) == null || colExcelParam.trim().isEmpty())) {
                    try {
                        gson2 = new Gson();
                        entete = (String[])gson2.fromJson(colExcelParam, String[].class);
                    }
                    catch (Exception gson2) {
                        // empty catch block
                    }
                }
                if (!(entetelibelle != null && entetelibelle.length != 0 || (libColExcelParam = arg0.getParameter("libColonneExcel")) == null || libColExcelParam.trim().isEmpty())) {
                    try {
                        gson2 = new Gson();
                        entetelibelle = (String[])gson2.fromJson(libColExcelParam, String[].class);
                    }
                    catch (Exception gson3) {
                        // empty catch block
                    }
                }
                if ((o = (ClassMAPTable)arg0.getSession().getAttribute("critere")) == null && arg0.getParameter("className") != null) {
                    String className = arg0.getParameter("className");
                    o = (ClassMAPTable)Class.forName(className).newInstance();
                }
                if (o != null && arg0.getParameter("nomTable") != null && !arg0.getParameter("nomTable").trim().isEmpty()) {
                    o.setNomTable(arg0.getParameter("nomTable"));
                }
                if ((entete == null || entete.length == 0) && o != null && (fields = ListeColonneTable.getFieldListeHeritage((ClassMAPTable)o)) != null && fields.length > 0) {
                    entete = new String[fields.length];
                    for (int i = 0; i < fields.length; ++i) {
                        entete[i] = fields[i].getName();
                    }
                }
                if (entete != null && (entetelibelle == null || entetelibelle.length != entete.length)) {
                    entetelibelle = entete;
                }
                if ((donneesPage = DonneesExport.recuperer((HttpSession)arg0.getSession(false), (String)arg0.getParameter("cleExport"))) != null && donneesPage.isComplet()) {
                    c = donneesPage.getListe();
                } else {
                    Connection connexion = null;
                    int prefetchOrigine = -1;
                    try {
                        connexion = new UtilDB().GetConn();
                        prefetchOrigine = ServletDownload.changerPrefetch(connexion, 1000);
                        c = (ClassMAPTable[])CGenUtil.rechercher((ClassMAPTable)o, null, null, (Connection)connexion, (String)awhere);
                    }
                    finally {
                        ServletDownload.fermerConnexion(connexion, prefetchOrigine);
                    }
                }
                if (c == null) {
                    c = new ClassMAPTable[]{};
                }
                TableauRecherche tr = new TableauRecherche(c, entete);
                if (entetelibelle != null && entetelibelle.length > 0) {
                    tr.setLibelleAffiche(entetelibelle);
                }
                String htmlStringBasPage = "";
                if (arg0.getParameter("recap") != null && !arg0.getParameter("recap").trim().isEmpty()) {
                    int nombre = tr.getData() != null ? tr.getData().length : c.length;
                    double montant = Utilitaire.stringToDouble((String)arg0.getParameter("recap"));
                    htmlStringBasPage = UtilitaireFormat.generateBasPage(nombre, montant);
                }
                if (ext.compareToIgnoreCase("xml") == 0) {
                    arg1.setContentType("text/xml; charset=UTF-8");
                    String donnee = tr.makeXmlExport();
                    if (donnee == null || donnee.trim().isEmpty()) {
                        donnee = "<?xml version=\"1.0\" encoding=\"UTF-8\"?> \r\n <tableau></tableau>\r\n";
                    } else if (donnee.startsWith("null")) {
                        donnee = donnee.substring(4).trim();
                    }
                    os.write(donnee.getBytes("UTF-8"));
                } else if (ext.compareToIgnoreCase("pdf") == 0) {
                    boolean estPaysage = false;
                    if ("1".equals(arg0.getParameter("landscape"))) {
                        estPaysage = true;
                    }
                    arg1.setContentType("application/pdf");
                    arg1.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
                    Document document = null;
                    document = estPaysage ? new Document(PageSize.A4.rotate(), 20.0f, 20.0f, 20.0f, 20.0f) : new Document(PageSize.A4, 20.0f, 20.0f, 20.0f, 20.0f);
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    try {
                        PdfWriter.getInstance((Document)document, (OutputStream)baos);
                        document.open();
                        String htmlStringEntete = UtilitaireFormat.generateEntete(titre, logo);
                        String tableHtml = tr.getHtmlPDF();
                        String fullHtml = htmlStringEntete + (tableHtml != null ? tableHtml : "") + htmlStringBasPage + "</body></html>";
                        fullHtml = fullHtml.replaceAll("(?is)<style.*?>.*?</style>", "");
                        HTMLWorker htmlWorker = new HTMLWorker((DocListener)document);
                        htmlWorker.parse((Reader)new StringReader(fullHtml));
                        document.close();
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                    System.out.println("PDF Created!");
                    arg1.setContentLength(baos.size());
                    baos.writeTo((OutputStream)os);
                    os.flush();
                } else if (ext.compareToIgnoreCase("csv") == 0) {
                    arg1.setContentType("text/csv; charset=UTF-8");
                    String csv = tr.makeCsvExport();
                    if (csv != null) {
                        os.write(csv.getBytes());
                    }
                }
                os.flush();
            }
        }
    }

    protected void doGet(HttpServletRequest arg0, HttpServletResponse arg1) throws ServletException, IOException {
        this.doPost(arg0, arg1);
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response) {
        try {
            String ext = request.getParameter("ext");
            if (ext.equalsIgnoreCase("xls")) {
                this.exporterExcel(request, response);
            }
        }
        catch (Exception var4) {
            var4.printStackTrace();
        }
    }

    private CellStyle getHeaderStyle(Workbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        Font boldFont = workbook.createFont();
        boldFont.setBoldweight((short)700);
        headerStyle.setFont(boldFont);
        headerStyle.setBorderTop((short)1);
        headerStyle.setBorderBottom((short)1);
        headerStyle.setBorderLeft((short)1);
        headerStyle.setBorderRight((short)1);
        return headerStyle;
    }

    public CellStyle getDataStyle(Workbook workbook) {
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderTop((short)1);
        dataStyle.setBorderBottom((short)1);
        dataStyle.setBorderLeft((short)1);
        dataStyle.setBorderRight((short)1);
        return dataStyle;
    }

    public CellStyle getTitleStyle(Workbook workbook) {
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBoldweight((short)700);
        titleFont.setFontHeightInPoints((short)12);
        titleStyle.setFont(titleFont);
        return titleStyle;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void exporterExcel(HttpServletRequest request, HttpServletResponse response) throws Exception {
        ServletOutputStream out = null;
        SXSSFWorkbook workbook = null;
        try {
            String titre;
            ClassMAPTable[] c;
            DonneesExport donneesPage;
            if ("1".equals(request.getParameter("template"))) {
                out = response.getOutputStream();
                this.exporterCanevasExcel(request, response, out);
                return;
            }
            String type = request.getParameter("donnee");
            boolean toutesLesDonnees = type != null && type.equalsIgnoreCase("1");
            String nomTable = request.getParameter("nomTable");
            Gson gson = new Gson();
            String[] colonneExcel = (String[])gson.fromJson(request.getParameter("colonneExcel"), String[].class);
            String[] libColonneExcel = (String[])gson.fromJson(request.getParameter("libColonneExcel"), String[].class);
            if (!(colonneExcel != null && colonneExcel.length != 0 || request.getParameter("entete") == null || request.getParameter("entete").trim().isEmpty())) {
                colonneExcel = Utilitaire.split((String)request.getParameter("entete"), (String)";");
            }
            if (!(libColonneExcel != null && libColonneExcel.length != 0 || request.getParameter("entetelibelle") == null || request.getParameter("entetelibelle").trim().isEmpty())) {
                libColonneExcel = Utilitaire.split((String)request.getParameter("entetelibelle"), (String)";");
            }
            if (colonneExcel == null || colonneExcel.length == 0) {
                colonneExcel = libColonneExcel;
            }
            if (libColonneExcel == null || libColonneExcel.length == 0) {
                libColonneExcel = colonneExcel;
            }
            if (colonneExcel == null) {
                colonneExcel = new String[]{};
            }
            if (libColonneExcel == null) {
                libColonneExcel = new String[]{};
            }
            if ((donneesPage = DonneesExport.recuperer((HttpSession)request.getSession(false), (String)request.getParameter("cleExport"))) != null && (!toutesLesDonnees || donneesPage.isComplet())) {
                c = donneesPage.getListe();
            } else {
                String requete = request.getParameter("requete");
                if (requete != null) {
                    requete = StringEscapeUtils.unescapeHtml4((String)requete);
                }
                if (requete == null || requete.trim().isEmpty() || requete.equalsIgnoreCase("null")) {
                    requete = "SELECT * FROM " + nomTable + " WHERE 1=1 " + (request.getParameter("awhere") != null ? request.getParameter("awhere") : "");
                }
                if (toutesLesDonnees) {
                    requete = requete.replaceAll("(?i)\\s*where\\s+r\\s+between\\s+\\d+\\s+and\\s+\\d+", "");
                    requete = requete.replaceAll("(?i)\\s*where\\s+rownum\\s*<=\\s*\\d+", "");
                }
                String className = request.getParameter("className");
                ClassMAPTable o = (ClassMAPTable)Class.forName(className).newInstance();
                o.setNomTable(nomTable);
                Connection connexion = null;
                int prefetchOrigine = -1;
                try {
                    connexion = new UtilDB().GetConn();
                    prefetchOrigine = ServletDownload.changerPrefetch(connexion, 1000);
                    c = (ClassMAPTable[])CGenUtil.rechercher((ClassMAPTable)o, (String)requete, (Connection)connexion);
                }
                finally {
                    ServletDownload.fermerConnexion(connexion, prefetchOrigine);
                }
            }
            if (c == null) {
                c = new ClassMAPTable[]{};
            }
            if (((titre = request.getParameter("titre")) == null || titre.trim().isEmpty() || "null".equalsIgnoreCase(titre.trim())) && ((titre = request.getParameter("nomTable")) == null || titre.trim().isEmpty() || "null".equalsIgnoreCase(titre.trim()))) {
                titre = "Liste";
            }
            titre = titre.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
            SimpleDateFormat formatDate = new SimpleDateFormat("yyyy-MM-dd");
            String fileName = titre + "-" + formatDate.format(new Date()) + ".xlsx";
            workbook = new SXSSFWorkbook(200);
            Sheet sheet = workbook.createSheet(WorkbookUtil.createSafeSheetName((String)titre));
            CellStyle headerStyle = this.getHeaderStyle((Workbook)workbook);
            CellStyle dataStyle = this.getDataStyle((Workbook)workbook);
            int[] largeurs = new int[libColonneExcel.length];
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < libColonneExcel.length; ++i) {
                String libelle = StringEscapeUtils.unescapeHtml4((String)libColonneExcel[i]);
                ClassMAPTable[] cell = headerRow.createCell(i);
                cell.setCellValue(libelle);
                cell.setCellStyle(headerStyle);
                largeurs[i] = libelle == null ? 0 : libelle.length();
            }
            Method[] getters = new Method[colonneExcel.length];
            if (c.length > 0) {
                for (int i = 0; i < colonneExcel.length; ++i) {
                    getters[i] = CGenUtil.getMethod((ClassMAPTable)c[0], (String)colonneExcel[i]);
                }
            }
            int rowNum = 1;
            for (ClassMAPTable cm : c) {
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < colonneExcel.length; ++i) {
                    Object value = getters[i] != null ? getters[i].invoke((Object)cm, new Object[0]) : null;
                    Cell cell = row.createCell(i);
                    cell.setCellStyle(dataStyle);
                    int longueur = this.remplirCellule(cell, value, formatDate);
                    if (i >= largeurs.length || longueur <= largeurs[i]) continue;
                    largeurs[i] = longueur;
                }
            }
            for (int i = 0; i < largeurs.length; ++i) {
                sheet.setColumnWidth(i, Math.min(Math.max(largeurs[i], 8) + 2, 255) * 256);
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            out = response.getOutputStream();
            workbook.write((OutputStream)out);
        }
        catch (Exception e) {
            e.printStackTrace();
            throw new Exception("Erreur lors de l'import : " + e.getMessage());
        }
        finally {
            if (workbook != null) {
                workbook.dispose();
            }
            if (out != null) {
                out.flush();
                out.close();
            }
        }
    }

    private int remplirCellule(Cell cell, Object value, SimpleDateFormat formatDate) {
        if (value == null) {
            cell.setCellValue("");
            return 0;
        }
        if (value instanceof Date) {
            String texte = formatDate.format((Date)value);
            cell.setCellValue(texte);
            return texte.length();
        }
        if (value instanceof Number) {
            cell.setCellValue(((Number)value).doubleValue());
            return Utilitaire.doubleWithoutExponential((double)((Number)value).doubleValue()).length();
        }
        if (value instanceof Boolean) {
            cell.setCellValue(((Boolean)value).booleanValue());
            return 5;
        }
        String texte = value.toString();
        if (texte.indexOf(38) >= 0) {
            texte = StringEscapeUtils.unescapeHtml4((String)texte);
        }
        texte = this.normalizeDateStringForExcel(texte);
        cell.setCellValue(texte);
        return texte.length();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void exporterCanevasExcel(HttpServletRequest request, HttpServletResponse response, ServletOutputStream out) throws Exception {
        String colonnesParam = request.getParameter("colonnes");
        if (colonnesParam == null || colonnesParam.trim().isEmpty()) {
            response.sendError(400, "Aucune colonne n'a ete fournie");
            return;
        }
        String nom = request.getParameter("nom");
        if (nom == null || nom.trim().isEmpty()) {
            nom = "canevas-import-multiple";
        }
        if ((nom = nom.trim().replaceAll("[\\\\/:*?\"<>|]", "_")).isEmpty()) {
            nom = "canevas-import-multiple";
        }
        String[] colonnes = colonnesParam.split(";");
        try (XSSFWorkbook workbook = new XSSFWorkbook();){
            XSSFSheet feuille = workbook.createSheet("Import");
            Row ligneEntete = feuille.createRow(0);
            CellStyle styleEntete = this.getHeaderStyle((Workbook)workbook);
            for (int i = 0; i < colonnes.length; ++i) {
                Cell cellule = ligneEntete.createCell(i);
                cellule.setCellValue(colonnes[i].trim());
                cellule.setCellStyle(styleEntete);
                feuille.autoSizeColumn(i);
                if (feuille.getColumnWidth(i) >= 4000) continue;
                feuille.setColumnWidth(i, 4000);
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + nom + ".xlsx\"");
            workbook.write((OutputStream)out);
        }
    }
}

