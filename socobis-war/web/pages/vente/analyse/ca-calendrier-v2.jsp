
<%--
    Created by IntelliJ IDEA.
    User: tokiniaina_judicael
    Date: 11/04/2025
--%>

<%@ page import="affichage.*" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.HashMap" %>
<%@ page import="utils.ConstanteAsync" %>
<%@ page import="utils.UrlUtils" %>
<%@ page import="java.sql.Date" %>
<%@ page import="java.time.LocalDate, java.time.format.DateTimeFormatter" %>
<%@ page import="utilitaire.Utilitaire" %>
<%@ page import="java.time.LocalTime" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Vector" %>
<%@ page import="bean.CGenUtil" %>
<%@ page import="produits.CategorieIngredient" %>
<%@ page import="vente.CaCalendrier" %>
<%@ page import="utils.CalendarUtil" %>
<%@ page import="vente.CaJourDetailPourCalendrier" %>


<!-- ====================================================== -->
<!-- 1. STYLE CSS                                           -->
<!-- ====================================================== -->

<style>

    /* Conteneur principal du tableau */
    .table-container {
        max-width: 100%;
        max-height: 80vh;
        overflow-y: auto;
        overflow-x: auto;
        border: 1px solid #ccc;
        padding: 0;
    }

    /* Tableau */
    table {
        border-collapse: collapse;
        width: 100%;
        table-layout: auto;
        min-width: fit-content;
    }

    /* Cellules du tableau */
    th, td {
        border: 1px solid #999;
        padding: 6px;
        text-align: right;
        font-size: 12px;
    }

    /* En-têtes */
    th {
        background-color: #f2f2f2;
        text-align: center;
        position: sticky;
        top: 0;
        z-index: 2;
    }

    /* Cellules représentant les jours */
    .jour-cell {
        text-align: center;
        position: sticky;
        left: 0;
        background: #fff;
        z-index: 1;
        width: 120px;
    }

    /* Première colonne : numéro du jour */
    .jour {
        text-align: left;
        position: sticky;
        left: 0;
        background: #fff;
        z-index: 3;
        min-width: 120px;
        max-width: 120px;
        white-space: nowrap;
    }

    /* Mise en évidence des dimanches */
    .dimanche {
        background-color: #fdd;
    }

    .ca {
        color: #000;
    }

    /* Affichage des montants */
    .montant {
        text-align: right;
    }

    /* Mise en évidence des totaux */
    .total {
        font-weight: bold;
    }

</style>


<%

try {

    // ======================================================
    // 2. RECUPERATION DU CONTEXTE UTILISATEUR
    // ======================================================

    // Récupération des informations stockées dans la session
    String lien = (String) session.getValue("lien");

    user.UserEJB u = (user.UserEJB) session.getValue("u");


    // ======================================================
    // 3. RECUPERATION ET PREPARATION DES DATES
    // ======================================================

    // Format de date utilisé dans cette page : jour/mois/année
    DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Récupération du paramètre HTTP "d"
    String dateEncours = request.getParameter("d");

    // Par défaut, on utilise la date actuelle
    LocalDate dtJour = LocalDate.now();

    // Si une date est fournie dans la requête,
    // on la convertit du format yyyy-MM-dd vers dd/MM/yyyy
    if (dateEncours != null) {

        dateEncours = CalendarUtil.castDateToFormat(
                dateEncours,
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                formatter
        );

        dtJour = LocalDate.parse(dateEncours, formatter);
    }

    // Si aucune date n'est fournie ou si elle est vide,
    // on utilise la date actuelle
    if (dateEncours == null || dateEncours.trim().isEmpty()) {

        LocalDate aujourdHui = LocalDate.now();

        dateEncours = aujourdHui.format(formatter);
    }


    // ======================================================
    // 4. PREPARATION DU CALENDRIER ET DES DONNEES
    // ======================================================

    // Calcul des dates de début et de fin à partir des paramètres
    // moisDebut, anneeDebut, moisFin et anneeFin
    String debutEtFinDeSemaine[] = CalendarUtil.getDebutFinAnnee(
            dtJour,
            request.getParameter("moisDebut"),
            request.getParameter("anneeDebut"),
            request.getParameter("moisFin"),
            request.getParameter("anneeFin")
    );

    // Format utilisé pour les heures
    DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("HH:mm");

    // Création de l'objet calendrier avec les bornes calculées
    CaCalendrier eta = new CaCalendrier(
            debutEtFinDeSemaine[0],
            debutEtFinDeSemaine[1]
    );

    // Récupération des données préparées par CaCalendrier
    String[] listeDate = eta.getListeMois();

    int[] listeJours = eta.getJours();

    HashMap<String, Double[]> total = eta.getTotal();


    // ======================================================
    // 5. PREPARATION DES URLS DE NAVIGATION
    // ======================================================

    // Récupération de l'URL actuelle
    String urlComplete = request.getRequestURL().toString();

    String queryString = request.getQueryString();

    // Conservation des paramètres présents dans l'URL
    if (queryString != null) {

        urlComplete += "?" + queryString;
    }

    // Construction des liens précédent et suivant
    String lienPrecedent = UrlUtils.modifierParametreDansUrl(
            urlComplete,
            "d",
            CalendarUtil.castDateToFormat(
                    debutEtFinDeSemaine[2],
                    formatter,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd")
            )
    );

    String lienSuivant = UrlUtils.modifierParametreDansUrl(
            urlComplete,
            "d",
            CalendarUtil.castDateToFormat(
                    debutEtFinDeSemaine[3],
                    formatter,
                    DateTimeFormatter.ofPattern("yyyy-MM-dd")
            )
    );


    // ======================================================
    // 6. PREPARATION DU CONTENU HTML DE LA MODALE
    // ======================================================

    // Construction du HTML de la fenêtre modale
    String temp = "";

    temp = temp +
            "<div class=\"modal fade\" id=\"linkModal\" tabindex=\"-1\" role=\"dialog\" aria-labelledby=\"linkModalLabel\" aria-hidden=\"true\">\r\n" +
            "  <div style='width:60%;background:transparent;' class=\"modal-dialog modal-dialog-centered\" role=\"dialog\">\r\n" +
            "    <div style=\"border-radius: 16px;padding:15px;overflow-y:auto;height:80vh\" class=\"modal-content\">\r\n" +
            "      <div class=\"modal-body\">\r\n" +
            "       <div id=\"modalContent\">\r\n>";

    temp +=
            "</div>\r\n" +
            "    </div>\r\n" +
            "   </div>\r\n" +
            "  </div>\r\n" +
            "</div>";

    // Page JSP utilisée comme destination
    String bute = "vente/analyse/ca-calendrier-v2.jsp";


    // ======================================================
    // 7. LISTE DES MOIS
    // ======================================================

    String[] mois = {
            "Janvier",
            "F&eacute;vrier",
            "Mars",
            "Avril",
            "Mai",
            "Juin",
            "Juillet",
            "Aout",
            "Septembre",
            "Octobre",
            "Novembre",
            "D&eacute;cembre"
    };

%>


<!-- ====================================================== -->
<!-- 8. DEBUT DE L'INTERFACE HTML                            -->
<!-- ====================================================== -->

<div class="content-wrapper">

    <section class="content-header">
        <h1>Tableau CA Journalier</h1>
    </section>


    <!-- ================================================== -->
    <!-- 9. FORMULAIRE DE FILTRAGE                           -->
    <!-- ================================================== -->

    <div style="width: 100%; display: flex; justify-content: space-between; align-items: end">

        <form
                class="col-md-6 col-xs-12 nopadding"
                action="<%=lien%>?but=<%= bute %>"
                method="Get"
                style="border-radius: 8px; display: flex; align-items: end;"
        >

            <!-- Sélection du mois et de l'année de début -->
            <div class="form-input col-md-4 col-xs-12 nopadding">

                <label class="input-label">
                    Mois & Ann&eacute;e D&eacute;but
                </label>

                <span style="display: flex; gap: 2px">

                    <select class="form-control" name="moisDebut">

                        <% for (int i = 0; i < mois.length; i++) {

                            String isSelected = "";

                            String moisDebutParam =
                                    request.getParameter("moisDebut");

                            if (
                                    moisDebutParam != null
                                    && moisDebutParam.equals(String.valueOf(i + 1))
                            ) {
                                isSelected = "selected";
                            }

                        %>

                            <option value="<%=i + 1%>" <%=isSelected%>>
                                <%=mois[i]%>
                            </option>

                        <% } %>

                    </select>


                    <% String defaultYear = String.valueOf(LocalDate.now().getYear()); %>

                    <input
                            class="form-control"
                            type="number"
                            name="anneeDebut"
                            value="<%=
                                (request.getParameter("anneeDebut") != null
                                && !request.getParameter("anneeDebut").trim().isEmpty())
                                ? request.getParameter("anneeDebut")
                                : defaultYear
                            %>"
                    >

                </span>

            </div>


            <!-- Sélection du mois et de l'année de fin -->
            <div class="form-input col-md-4 col-xs-12">

                <label class="input-label">
                    Mois & Ann&eacute;e Fin
                </label>

                <span style="display: flex; gap: 2px">

                    <select class="form-control" name="moisFin">

                        <% for (int i = 0; i < mois.length; i++) {

                            String isSelected = "";

                            String moisFinParam =
                                    request.getParameter("moisFin");

                            if (
                                    moisFinParam != null
                                    && moisFinParam.equals(String.valueOf(i + 1))
                            ) {
                                isSelected = "selected";
                            }

                        %>

                            <option value="<%=i + 1%>" <%=isSelected%>>
                                <%=mois[i]%>
                            </option>

                        <% } %>

                    </select>


                    <input
                            class="form-control"
                            type="number"
                            name="anneeFin"
                            value="<%=
                                (request.getParameter("anneeFin") != null
                                && !request.getParameter("anneeFin").trim().isEmpty())
                                ? request.getParameter("anneeFin")
                                : defaultYear
                            %>"
                    >

                </span>

            </div>


            <!-- Paramètre caché contenant la destination JSP -->
            <input
                    type="hidden"
                    value="<%=bute%>"
                    name="but"
            >


            <!-- Bouton de soumission -->
            <div class="form-input col-md-4 col-xs-12">

                <button
                        class="btn btn-primary btn-small"
                        style="width: 70%; height: 32px; text-align: center"
                        type="submit"
                >
                    Afficher
                </button>

            </div>

        </form>

    </div>


    <!-- ================================================== -->
    <!-- 10. LEGENDE                                         -->
    <!-- ================================================== -->

    <div class="legend">

        <%-- <span class="occupe">Diffuser</span> --%>
        <%-- <span class="disponible">Disponible</span> --%>
        <%-- <span class="en-attente">En attente</span> --%>

    </div>


    <!-- ================================================== -->
    <!-- 11. TABLEAU DU CHIFFRE D'AFFAIRES                   -->
    <!-- ================================================== -->

    <div class="table-container">

        <table>

            <!-- En-tête : colonnes des jours et des mois -->
            <thead>

                <tr style="position: sticky; top: 0; z-index: 5;">

                    <th class="jour-cell jour">
                        Jours
                    </th>


                    <!-- Une paire de colonnes pour chaque mois -->
                    <% for (int i = 0; i < listeDate.length; i++) { %>

                        <th class="jour-cell" style="width: 50px;">
                            DATE
                        </th>

                        <th class="jour-cell">
                            <%= listeDate[i].toUpperCase() %>
                        </th>

                    <% } %>

                </tr>

            </thead>


            <!-- Corps du tableau : données journalières -->
            <tbody>


                <!-- Boucle extérieure : parcours des jours -->
                <% for (int i = 0; i < listeJours.length; i++) {

                    int jour = listeJours[i];

                %>

                    <tr>

                        <!-- Première colonne : numéro du jour -->
                        <td class="jour-cell jour">
                            <%=jour%>
                        </td>


                        <!-- Boucle intérieure : parcours des mois -->
                        <% for (int j = 0; j < listeDate.length; j++) { %>


                            <%

                                // Récupération des données pour un jour et un mois
                                CaJourDetailPourCalendrier[] caJours =
                                        eta.getReservationByTime(jour, listeDate[j]);

                                // Vérification de l'existence des données
                                if (caJours != null && caJours.length > 0) {

                                    // Détection du dimanche
                                    boolean isDimanche2 =
                                            caJours[0].getJourLib().equalsIgnoreCase("Dimanche");

                                    // Récupération du chiffre d'affaires
                                    double montant = caJours[0].getMontant();

                                    // Récupération de l'abréviation du jour
                                    String jj =
                                            caJours[0].getJourLib().substring(0, 3) + ".";

                            %>


                                <!-- Colonne : nom abrégé du jour -->
                                <td class="jour-cell <%= isDimanche2 ? "dimanche" : "" %>">
                                    <%=jj%>
                                </td>


                                <!-- Colonne : montant du chiffre d'affaires -->
                                <td class="jour-cell <%= isDimanche2 ? "dimanche" : "" %> montant">

                                    <%= montant > 0
                                            ? String.format("%,.2f", montant)
                                            : "-"
                                    %>

                                </td>


                            <% } else { %>


                                <!-- Aucune donnée disponible pour ce jour et ce mois -->

                                <td class="jour-cell">
                                    -
                                </td>

                                <td class="jour-cell montant">
                                    -
                                </td>


                            <% } %>

                        <% } %>

                    </tr>

                <% } %>

            </tbody>


            <!-- ================================================== -->
            <!-- 12. PIED DU TABLEAU : TOTAUX ET MOYENNES            -->
            <!-- ================================================== -->

            <tfoot>


                <!-- Total du chiffre d'affaires par mois -->
                <tr>

                    <td class="jour-cell jour total">
                        TOTAL CA AR
                    </td>


                    <% for (int k = 0; k < listeDate.length; k++) {

                        Double[] tab = total.get(listeDate[k]);

                    %>

                        <td class="jour-cell montant total" colspan="2">

                            <%= (tab != null
                                    && tab.length > 0
                                    && tab[0] != null
                                    && tab[0] > 0)
                                    ? String.format("%,.2f", tab[0])
                                    : "-"
                            %>

                        </td>

                    <% } %>

                </tr>


                <!-- Chiffre d'affaires journalier moyen par mois -->
                <tr>

                    <td class="jour-cell jour total">
                        CA JR MOYEN
                    </td>


                    <% for (int k = 0; k < listeDate.length; k++) {

                        Double[] tab = total.get(listeDate[k]);

                    %>

                        <td class="jour-cell montant total" colspan="2">

                            <%= (tab != null
                                    && tab.length > 1
                                    && tab[1] != null
                                    && tab[1] > 0)
                                    ? String.format("%,.2f", tab[1])
                                    : "-"
                            %>

                        </td>

                    <% } %>

                </tr>


            </tfoot>

        </table>

    </div>

</div>


<!-- ====================================================== -->
<!-- 13. AFFICHAGE DE LA MODALE                              -->
<!-- ====================================================== -->

<% out.println(temp); %>


<!-- ====================================================== -->
<!-- 14. GESTION DES EXCEPTIONS                              -->
<!-- ====================================================== -->

<%
} catch (Exception e) {

    e.printStackTrace();

}
%>
