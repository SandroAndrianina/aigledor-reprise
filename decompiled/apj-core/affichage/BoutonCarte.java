/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.commons.lang3.StringEscapeUtils
 */
package affichage;

import bean.CGenUtil;
import bean.ClassMAPTable;
import java.lang.reflect.Method;
import java.net.URLEncoder;
import org.apache.commons.lang3.StringEscapeUtils;
import utilitaire.Utilitaire;

public class BoutonCarte {
    private final String lien;
    private String[] colonnes = new String[]{"id"};
    private String[] nomsParam;
    private String libelle = "";
    private String classe = "btn btn-primary pull-left";
    private String nomFonctionCondition;

    public String getNomFonctionCondition() {
        return this.nomFonctionCondition;
    }

    public void setNomFonctionCondition(String nomFonctionCondition) {
        this.nomFonctionCondition = nomFonctionCondition;
    }

    public BoutonCarte(String lien) {
        this.lien = lien;
    }

    public String getLien() {
        return this.lien;
    }

    public String[] getColonnes() {
        return this.colonnes;
    }

    public void setColonnes(String[] colonnes) {
        this.colonnes = colonnes;
    }

    public String[] getNomsParam() {
        return this.nomsParam;
    }

    public void setNomsParam(String[] nomsParam) {
        this.nomsParam = nomsParam;
    }

    public String getLibelle() {
        return this.libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getClasse() {
        return this.classe;
    }

    public void setClasse(String classe) {
        this.classe = classe;
    }

    public String construireUrl(ClassMAPTable objet) throws Exception {
        int sep;
        StringBuilder url = new StringBuilder(this.lien);
        int n = sep = this.lien.contains("?") ? 38 : 63;
        if (this.colonnes != null) {
            for (int i = 0; i < this.colonnes.length; ++i) {
                Object v = CGenUtil.getValeurFieldByMethod(objet, this.colonnes[i]);
                String nom = this.nomsParam != null && i < this.nomsParam.length ? this.nomsParam[i] : this.colonnes[i];
                url.append((char)sep).append(URLEncoder.encode(nom, "UTF-8")).append('=').append(URLEncoder.encode(v == null ? "" : String.valueOf(v), "UTF-8"));
                sep = 38;
            }
        }
        return url.toString();
    }

    public String genererHtml(ClassMAPTable objet) throws Exception {
        String marge = "";
        if (this.classe.contains("pull-right")) {
            marge = "margin-left:8px;";
        } else if (this.classe.contains("pull-left")) {
            marge = "margin-right:8px;";
        }
        String h = "<a href=\"" + StringEscapeUtils.escapeHtml4((String)this.construireUrl(objet)) + "\" class=\"" + this.classe + " btn-action-mobile\" style=\"width:auto;" + marge + "\">" + Utilitaire.champNull(this.libelle) + "</a>";
        return h;
    }

    public boolean visible(ClassMAPTable objet) {
        try {
            String nomFonction = Utilitaire.champNull(this.getNomFonctionCondition());
            if (nomFonction.isEmpty()) {
                return false;
            }
            Method m = objet.getClass().getMethod(nomFonction, new Class[0]);
            Object resultat = m.invoke((Object)objet, new Object[0]);
            if (resultat instanceof Boolean) {
                return (Boolean)resultat;
            }
            return false;
        }
        catch (Exception e) {
            return false;
        }
    }
}

