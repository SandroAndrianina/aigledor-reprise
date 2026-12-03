
<%@ page import="java.util.Map" %>
<%@ page import="java.sql.Connection" %>
<%@ page import="vente.CaCalendrier" %>
<%@ page import="utilitaire.UtilDB" %>

<%
    Connection c = null;

    String dateDebut = "01/01/2026";
    String dateFin = "31/12/2026";

    try {
        // Open database connection
        c = new UtilDB().GetConn();

        // Initialize calendar
        CaCalendrier calendrier = new CaCalendrier(dateDebut, dateFin);

        // Calculate weekly CA
        Map<String, Map<Integer, Double>> weeklyCA =
            calendrier.calculerCaHebdomadaire(dateDebut, dateFin, c);

        // Display raw weekly data
        for (String month : weeklyCA.keySet()) {

            out.println("<h3>" + month + "</h3>");

            for (Map.Entry<Integer, Double> week :
                    weeklyCA.get(month).entrySet()) {

                out.println("Week: " + week.getKey() + "<br>");
                out.println("CA: " + week.getValue() + " Ar<br><br>");
            }

            out.println("<hr>");
        }

    } finally {
        if (c != null) {
            c.close();
        }
    }
%>
