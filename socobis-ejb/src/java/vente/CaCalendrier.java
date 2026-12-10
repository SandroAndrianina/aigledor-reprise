package vente;

import bean.CGenUtil;
import utilitaire.UtilDB;
import utilitaire.Utilitaire;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

import vente.VenteCaEvolution;

public class CaCalendrier {
    String[] listeMois;
    HashMap<String, Map<String, List<CaJourDetailPourCalendrier>>> caMensuels;
    String[] listeDate;
    HashMap<String, Vector> reservations;
    int [] jours;
    HashMap<String,Double[]> total = new HashMap<>();
    public CaCalendrier(String dtMin,String dtMax) throws Exception {
        Connection c=null;
        try {
            c = new UtilDB().GetConn();
            this.jours = new int[31];
            for (int i = 0; i < 31; i++) {
                jours[i] = i+1;
            }
            this.setListeDate(dtMin,dtMax);
            this.setReservations(dtMin,dtMax,c);
            this.setCaMensuels();
            this.setTotal();
        }
        catch (Exception e) {
            throw e;
        }
        finally {
            if(c!=null)c.close();
        }
    }

    public int[] getJours() {
        return jours;
    }

    public void setJours(int[] jours) {
        this.jours = jours;
    }

    public String[] getListeDate() {
        return listeDate;
    }

    public void setListeDate(String dtMin,String dtMax) {
//        if(Utilitaire.diffJourDaty(dtMax,dtMin)<0)throw new Exception("Date sup inferieur a date Inf");
        int day = Utilitaire.diffJourDaty(dtMax, dtMin);
        String liste[]=new String[day];
        for (int i = 0; i < day; i++) {
            liste[i]=Utilitaire.formatterDaty(Utilitaire.ajoutJourDate(dtMin,i))  ;
        }
        this.listeDate = liste;
    }

    public HashMap<String, Vector> getReservations() {
        return reservations;
    }

    public void setReservations(String dMin,String dMax,Connection c) throws Exception {
        CaJourDetailPourCalendrier res = new CaJourDetailPourCalendrier();
        if(dMin==null||dMin.compareToIgnoreCase("")==0)dMin=Utilitaire.formatterDaty(Utilitaire.getDebutSemaine(Utilitaire.dateDuJourSql())) ;
        String[] colInt={"daty"};
        String[] valInt={dMin,dMax};
        this.reservations= CGenUtil.rechercher2D(res,colInt,valInt,"daty",c,"");
    }

    public HashMap<String, Map<String, List<CaJourDetailPourCalendrier>>> getCaMensuels() {
        return caMensuels;
    }

    public void setCaMensuels(HashMap<String, Map<String, List<CaJourDetailPourCalendrier>>> caMensuels) {
        this.caMensuels = caMensuels;
    }

    public void setCaMensuels() {
        this.caMensuels = fusionParMois(this.getReservations());
        // Générer la liste complète de tous les mois entre min et max, même sans données
        this.listeMois = genererTousLesMois();
        
        // Initialiser les mois vides pour éviter les NullPointerException
        for (String mois : listeMois) {
            if (!caMensuels.containsKey(mois)) {
                caMensuels.put(mois, new HashMap<>());
            }
        }
    }

    private String[] genererTousLesMois() {
        if (listeDate == null || listeDate.length == 0) {
            return new String[]{};
        }
        
        DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE);
        LinkedHashMap<String, Boolean> moisMap = new LinkedHashMap<>();
        
        // Extraire la première et dernière date pour parcourir tous les mois
        LocalDate debut = LocalDate.parse(listeDate[0], inputFormat);
        LocalDate fin = LocalDate.parse(listeDate[listeDate.length - 1], inputFormat);
        
        // Parcourir chaque jour et ajouter le mois correspondant
        LocalDate courant = debut;
        while (!courant.isAfter(fin)) {
            String cleMois = courant.getMonth().getDisplayName(TextStyle.FULL, Locale.FRANCE)
                    + " " + courant.getYear();
            moisMap.putIfAbsent(cleMois, true);
            courant = courant.plusMonths(1).withDayOfMonth(1);
        }
        
        return moisMap.keySet().toArray(new String[]{});
    }

    public HashMap<String, Map<String,List<CaJourDetailPourCalendrier>>> fusionParMois(HashMap<String, Vector> caJour) {
        HashMap<String, Map<String,List<CaJourDetailPourCalendrier>>> resultat = new LinkedHashMap<>();
        DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE);
        for (String dateStr:listeDate) {

            Vector valeursJour = caJour.get(dateStr);
            if (valeursJour!=null){
                LocalDate date = LocalDate.parse(dateStr, inputFormat);

                String cleMois = date.getMonth().getDisplayName(TextStyle.FULL, Locale.FRANCE)
                        + " " + date.getYear();
                String cleJour = String.valueOf(date.getDayOfMonth());
                resultat.putIfAbsent(cleMois, new HashMap<>());
                resultat.get(cleMois).putIfAbsent(cleJour, new ArrayList<>());
                resultat.get(cleMois).get(cleJour).addAll(valeursJour);
            }
        }
        return resultat;
    }

    public void setTotal() {
        // total[0] - Montant Total
        // total[1] - Moyenne Total
        this.total = new HashMap<>();
        for (String dt : listeMois) {
            double montantTotal = 0;
            double moyenne = 0;
            int count = 0;
            Map<String, List<CaJourDetailPourCalendrier>> caJours = this.caMensuels.get(dt);
            for (Map.Entry<String, List<CaJourDetailPourCalendrier>> entry : caJours.entrySet()) {
                String cle = entry.getKey();
                List<CaJourDetailPourCalendrier> v = entry.getValue();
                if (v != null) {
                    for (Object o:v){
                        CaJourDetailPourCalendrier res = (CaJourDetailPourCalendrier) o;
                        montantTotal += res.getMontant();
                    }
                    count += v.size();
                }
            }
            moyenne += montantTotal / count;
            total.put(dt,new Double[]{montantTotal,moyenne});
        }
    }

    public HashMap<String, Double[]> getTotal() {
        return total;
    }

    public String[] getListeMois() {
        return listeMois;
    }

    public void setListeMois(String[] listeMois) {
        this.listeMois = listeMois;
    }

    public CaJourDetailPourCalendrier [] getReservationByTime(int jour, String mois) throws Exception {
        System.out.println(mois+"  "+jour);
        List<CaJourDetailPourCalendrier> res = this.caMensuels.get(mois).get(String.valueOf(jour));
        if (res == null) {
            return null;
        }
        System.out.println(res.size());
        return res.toArray(new CaJourDetailPourCalendrier[]{});
    }

    public String intToStringDate(int mois, int annee){
        if (mois < 1 || mois >12) {
            return "error: month is out of range";
        }

        String result;

        String m = Integer.toString(mois);
        String a = Integer.toString(annee);

        if (mois < 10) {
            result = a+"-0"+m;
            return result;
        }

        result = a+"-"+m;
        return result;

    }

    public Map<String, Map<Integer, Double>> calculerCaHebdomadaire(String dMin,String dMax,Connection c) throws Exception {
        //0. the result
        Map<String, Map<Integer, Double>> weeklyCA = new TreeMap<>();

        //1. retrieve the daily CA
        CaJourDetailPourCalendrier res = new CaJourDetailPourCalendrier();

        if(dMin==null||dMin.compareToIgnoreCase("")==0) {
            dMin=Utilitaire.formatterDaty(Utilitaire.getDebutSemaine(Utilitaire.dateDuJourSql()));
        }
        String[] colInt={"daty"};
        String[] valInt={dMin,dMax};

        HashMap<String, Vector> dailyCARecords = CGenUtil.rechercher2D(res,colInt,valInt,"daty",c,"");

        //2. visit each records of dailyCARecords
        for (String keyDate : dailyCARecords.keySet()) { // visit each vector
            for (Object CARecord : dailyCARecords.get(keyDate)) { // visit CA records inside each Vector

                // 3.1.Cast the Object into CaJourDetailPourCalendrier
                CaJourDetailPourCalendrier record = (CaJourDetailPourCalendrier) CARecord;

                // 3.2.reads its month, year and "semainemois"
                int mois = record.getMois();
                int annee = record.getAnnee();
                int semainemois = record.getSemainemois();
                //the most important
                double dailyMontant = record.getMontant();

                //build the key
                String key = this.intToStringDate(mois, annee); // "mois annee"

                    if (!weeklyCA.containsKey(key)) { // 4.1.verify the month doesn't exist

                        // 4.2.create the month in the Map if it doesn't exist
                        Map<Integer, Double> listWeek = new HashMap<>();
                        weeklyCA.put(key, listWeek);
                
                    }

                    if (!weeklyCA.get(key).containsKey(semainemois)) { // 5.1.verify the week doesn't exist

                        // 5.2.create the week in this month if it doesn't exist
                        weeklyCA.get(key).put(semainemois, 0.0);

                    }

                    // 6.1.compute the new amount
                    double currentSum = weeklyCA.get(key).getOrDefault(semainemois, 0.0);
                    double newMontant = currentSum + dailyMontant;

                    // 6.2.add the record's "montant" to that week's total
                    weeklyCA.get(key).replace(semainemois, newMontant);

            }
        }

        return weeklyCA;

    }

    int convertMois(String lib) {
        return Integer.parseInt(lib.split("/")[0]);
    }

    int convertAnnee(String lib) {
        return Integer.parseInt(lib.split("/")[1]);
    }

    public int getSemainemois(Date daty, Connection c) throws Exception{
        int semainemois;
        String sql = "SELECT ca_j.semainemois "
                + "FROM CA_JOUR_DETAILS_CA ca_j "
                + "JOIN VENTE_CA_EVOLUTION v_ca "
                + "ON ca_j.daty = v_ca.daty "
                + "WHERE v_ca.daty = ? "
                + "LIMIT 1";
        //eviter les injections SQL
        PreparedStatement statement;
        statement = c.prepareStatement(sql);
        statement.setDate(1, new java.sql.Date(daty.getTime()));
        ResultSet res = statement.executeQuery();

        if(res.next()) {
            semainemois = res.getInt("semainemois");
        }else{
            semainemois = 1;
        }

        return semainemois;
    }

    public Map<String, Map<Integer, Integer>> calculerNbVenteHebdo(String dMin,String dMax,Connection c) throws Exception{
        //0. the result
        Map<String, Map<Integer, Integer>> weeklyNbVente = new TreeMap<>();

        //1. retrieve the daily NB vente
        VenteCaEvolution res = new VenteCaEvolution();

        if(dMin==null||dMin.compareToIgnoreCase("")==0) {
            dMin=Utilitaire.formatterDaty(Utilitaire.getDebutSemaine(Utilitaire.dateDuJourSql()));
        }
        String[] colInt={"daty"};
        String[] valInt={dMin,dMax};

        HashMap<String, Vector> dailyNbVente = CGenUtil.rechercher2D(res,colInt,valInt,"daty",c,"");

        //2. visit each records of dailyCARecords
        for (String keyDate : dailyNbVente.keySet()) { // visit each vector
            for (Object VenteRecord : dailyNbVente.get(keyDate)) { // visit CA records inside each Vector

                // 3.1.Cast the Object into CaJourDetailPourCalendrier
                VenteCaEvolution record = (VenteCaEvolution) VenteRecord;

                // 3.2.reads its month, year and "semainemois"
                int mois = this.convertMois(record.getMoisanneelib());
                int annee = this.convertAnnee(record.getMoisanneelib());
                int semainemois = this.getSemainemois(record.getDaty(), c);
                //the most important
                int NbVenteDaily = (int) record.getVentes_jour();

                //build the key
                String key = this.intToStringDate(mois, annee); // "mois annee"

                    if (!weeklyNbVente.containsKey(key)) { // 4.1.verify the month doesn't exist

                        // 4.2.create the month in the Map if it doesn't exist
                        Map<Integer, Integer> listWeek = new HashMap<>();
                        weeklyNbVente.put(key, listWeek);
                
                    }

                    if (!weeklyNbVente.get(key).containsKey(semainemois)) { // 5.1.verify the week doesn't exist

                        // 5.2.create the week in this month if it doesn't exist
                        weeklyNbVente.get(key).put(semainemois, 0);

                    }

                    // 6.1.compute the new amount
                    int currentSum = weeklyNbVente.get(key).getOrDefault(semainemois, 0);
                    int newNbVente = currentSum + NbVenteDaily;

                    // 6.2.add the record's "montant" to that week's total
                    weeklyNbVente.get(key).replace(semainemois, newNbVente);

            }
        }

        return weeklyNbVente;
    }
}