
<%@ page import="java.util.Map" %>
<%@ page import="java.util.TreeMap" %>
<%@ page import="java.time.LocalDate" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.sql.Connection" %>
<%@ page import="utilitaire.UtilDB" %>
<%@ page import="vente.CaCalendrier" %>
<%@ page import="utils.CalendarUtil" %>

<style>
    .table-container {
        max-width: 100%;
        max-height: 80vh;
        overflow: auto;
        border: 1px solid #ccc;
    }

    table {
        border-collapse: collapse;
        width: 100%;
    }

    th, td {
        border: 1px solid #999;
        padding: 8px;
        font-size: 13px;
    }

    th {
        background-color: #f2f2f2;
        text-align: center;
    }

    td {
        text-align: right;
    }

    .total {
        font-weight: bold;
        background-color: #f2f2f2;
    }

    .month {
        text-align: left;
    }
</style>

<%
Connection c = null;

try {
    out.println("TEST JSP EXECUTION");

    // 1. APJ session context
    String lien = (String) session.getValue("lien");
    user.UserEJB u = (user.UserEJB) session.getValue("u");

    // 2. Date parameters
    DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy");

    String dateEncours = request.getParameter("d");
    LocalDate dtJour = LocalDate.now();

    if (dateEncours != null && !dateEncours.trim().isEmpty()) {
        dateEncours = CalendarUtil.castDateToFormat(
            dateEncours,
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            formatter
        );

        dtJour = LocalDate.parse(dateEncours, formatter);
    } else {
        dateEncours = dtJour.format(formatter);
    }

    // 3. Calculate date range
    String[] dates = CalendarUtil.getDebutFinAnnee(
        dtJour,
        request.getParameter("moisDebut"),
        request.getParameter("anneeDebut"),
        request.getParameter("moisFin"),
        request.getParameter("anneeFin")
    );

    String dateDebut = dates[0];
    String dateFin = dates[1];

    // 4. Initialize calendar and calculate weekly CA
    CaCalendrier calendrier = new CaCalendrier(dateDebut, dateFin);

    c = new UtilDB().GetConn();

    Map<String, Map<Integer, Double>> weeklyCA =
        calendrier.calculerCaHebdomadaire(dateDebut, dateFin, c);

    // 5. Navigation destination
    String bute = "vente/analyse/ca-hebdomadaire.jsp";

    String[] mois = {
        "Janvier", "Février", "Mars", "Avril",
        "Mai", "Juin", "Juillet", "Août",
        "Septembre", "Octobre", "Novembre", "Décembre"
    };

    double totalGeneral = 0.0;
%>

<div class="content-wrapper">

    <section class="content-header">
        <h1>Tableau CA Hebdomadaire</h1>
    </section>

    <!-- DATE FILTER -->
    <div style="width:100%; display:flex; align-items:end;">

        <form
            class="col-md-6 col-xs-12 nopadding"
            action="<%=lien%>?but=<%=bute%>"
            method="GET"
            style="display:flex; align-items:end;"
        >

            <div class="form-input col-md-4 col-xs-12 nopadding">
                <label class="input-label">Mois & Année Début</label>

                <span style="display:flex; gap:2px;">
                    <select class="form-control" name="moisDebut">
                        <% for (int i = 0; i < mois.length; i++) {
                            String selected = "";
                            String param = request.getParameter("moisDebut");

                            if (param != null && param.equals(String.valueOf(i + 1))) {
                                selected = "selected";
                            }
                        %>
                            <option value="<%=i + 1%>" <%=selected%>>
                                <%=mois[i]%>
                            </option>
                        <% } %>
                    </select>

                    <input
                        class="form-control"
                        type="number"
                        name="anneeDebut"
                        value="<%=
                            request.getParameter("anneeDebut") != null
                            ? request.getParameter("anneeDebut")
                            : String.valueOf(LocalDate.now().getYear())
                        %>"
                    >
                </span>
            </div>

            <div class="form-input col-md-4 col-xs-12">
                <label class="input-label">Mois & Année Fin</label>

                <span style="display:flex; gap:2px;">
                    <select class="form-control" name="moisFin">
                        <% for (int i = 0; i < mois.length; i++) {
                            String selected = "";
                            String param = request.getParameter("moisFin");

                            if (param != null && param.equals(String.valueOf(i + 1))) {
                                selected = "selected";
                            }
                        %>
                            <option value="<%=i + 1%>" <%=selected%>>
                                <%=mois[i]%>
                            </option>
                        <% } %>
                    </select>

                    <input
                        class="form-control"
                        type="number"
                        name="anneeFin"
                        value="<%=
                            request.getParameter("anneeFin") != null
                            ? request.getParameter("anneeFin")
                            : String.valueOf(LocalDate.now().getYear())
                        %>"
                    >
                </span>
            </div>

            <input type="hidden" name="but" value="<%=bute%>">

            <div class="form-input col-md-4 col-xs-12">
                <button
                    class="btn btn-primary btn-small"
                    type="submit"
                    style="width:70%; height:32px;"
                >
                    Afficher
                </button>
            </div>

        </form>
    </div>

    <!-- WEEKLY CA TABLE -->
    <div class="table-container">
        <table>
            <thead>
                <tr>
                    <th>Mois</th>
                    <th>Semaine</th>
                    <th>Chiffre d'affaires (Ar)</th>
                </tr>
            </thead>

            <tbody>
                <%
                for (Map.Entry<String, Map<Integer, Double>> monthEntry
                        : weeklyCA.entrySet()) {

                    String yearMonth = monthEntry.getKey();

                    String[] splitDate = yearMonth.split("-");

                    int monthIndex = Integer.parseInt(splitDate[1]);

                    String month = mois[monthIndex-1];

                    // Sort weeks numerically
                    Map<Integer, Double> weeks =
                        new TreeMap<Integer, Double>(monthEntry.getValue());

                    double totalMonth = 0.0;

                    for (Map.Entry<Integer, Double> weekEntry
                            : weeks.entrySet()) {

                        double amount = weekEntry.getValue();
                        totalMonth += amount;
                %>
                    <tr>
                        <td class="month"><% out.println(splitDate[0]+" "+month); %></td>
                        <td>Semaine <%=weekEntry.getKey()%></td>
                        <td><%=String.format("%,.2f", amount)%></td>
                    </tr>
                <%
                    }

                    totalGeneral += totalMonth;
                %>
                    <tr class="total">
                        <td colspan="2">TOTAL <%=month%></td>
                        <td><%=String.format("%,.2f", totalMonth)%></td>
                    </tr>
                <%
                }
                %>
            </tbody>

            <tfoot>
                <tr class="total">
                    <td colspan="2">TOTAL GÉNÉRAL</td>
                    <td><%=String.format("%,.2f", totalGeneral)%></td>
                </tr>
            </tfoot>
        </table>
    </div>

</div>

<%
} catch (Exception e) {
    e.printStackTrace();
    out.println("<p>Erreur lors du chargement du CA hebdomadaire : "
        + e.getMessage() + "</p>");
} finally {
    if (c != null) {
        try {
            c.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
%>
