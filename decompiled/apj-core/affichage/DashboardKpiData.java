/*
 * Decompiled with CFR 0.152.
 */
package affichage;

public class DashboardKpiData {
    private String titre;
    private String valeur;
    private String variation;
    private String standard;
    private String libelleStandard = "Standard";
    private Tendance tendance = Tendance.stable;
    private boolean alerte;
    private boolean principal;

    public DashboardKpiData(String titre, String valeur, String variation, String standard) {
        this.titre = titre;
        this.valeur = valeur;
        this.variation = variation;
        this.standard = standard;
    }

    public String getTitre() {
        return this.titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getValeur() {
        return this.valeur;
    }

    public void setValeur(String valeur) {
        this.valeur = valeur;
    }

    public String getVariation() {
        return this.variation;
    }

    public void setVariation(String variation) {
        this.variation = variation;
    }

    public String getStandard() {
        return this.standard;
    }

    public void setStandard(String standard) {
        this.standard = standard;
    }

    public String getLibelleStandard() {
        return this.libelleStandard;
    }

    public void setLibelleStandard(String libelleStandard) {
        this.libelleStandard = libelleStandard;
    }

    public Tendance getTendance() {
        return this.tendance;
    }

    public void setTendance(Tendance tendance) {
        this.tendance = tendance == null ? Tendance.stable : tendance;
    }

    public boolean isAlerte() {
        return this.alerte;
    }

    public void setAlerte(boolean alerte) {
        this.alerte = alerte;
    }

    public boolean isPrincipal() {
        return this.principal;
    }

    public void setPrincipal(boolean principal) {
        this.principal = principal;
    }

    public static enum Tendance {
        hausse,
        baisse,
        stable;

    }
}

