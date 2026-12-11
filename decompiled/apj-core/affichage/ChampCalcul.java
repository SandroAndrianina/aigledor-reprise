/*
 * Decompiled with CFR 0.152.
 */
package affichage;

import affichage.Champ;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import utilitaire.Utilitaire;

public class ChampCalcul
extends Champ {
    public ChampCalcul() {
    }

    public ChampCalcul(String nom) {
        super(nom);
    }

    @Override
    public void makeHtml() throws Exception {
        String temp = "";
        if (!this.getVisible()) {
            temp = "<input data-type='nombre' name=" + this.getNom() + " type='hidden' class=" + this.getCss() + "  id=" + this.getNom() + " value='" + Utilitaire.doubleWithoutExponential(Utilitaire.stringToDouble(this.getValeur()), this.getFormulaire().getObjet().getNombreApresVirgule()) + "' onblur=\"calculer('" + this.getNom() + "')\" " + this.getAutre() + ">";
        } else {
            String nb = "";
            Pattern pattern = Pattern.compile(".*_(\\d+)$");
            Matcher matcher = pattern.matcher(this.getNom());
            if (matcher.matches()) {
                String number;
                nb = number = matcher.group(1);
            }
            String valeurFormatee = "";
            try {
                double valeurDouble = Utilitaire.stringToDouble(this.getValeur());
                if (valeurDouble != 0.0) {
                    boolean estEntier;
                    boolean bl = estEntier = valeurDouble % 1.0 == 0.0;
                    if (estEntier) {
                        long valeurLong = (long)valeurDouble;
                        valeurFormatee = Utilitaire.formaterAr(valeurLong);
                    } else {
                        valeurFormatee = Utilitaire.formaterAr(valeurDouble);
                    }
                } else {
                    valeurFormatee = "0";
                }
            }
            catch (Exception e) {
                valeurFormatee = Utilitaire.doubleWithoutExponential(Utilitaire.stringToDouble(this.getValeur()));
            }
            temp = "<input data-type='nombre' name=" + this.getNom() + " type=" + this.getType() + " class=" + this.getCss() + "  id=" + this.getNom() + " value='" + valeurFormatee + "' onblur=\"calculer('" + this.getNom() + "'); formaterAvecSeparateurMillier(this);\" oninput=\"formaterAvecSeparateurMillier(this); if(this.value !== '') { synchro(this,checkbox" + nb + ".id) }\"" + this.getAutre() + ">";
        }
        this.setHtml(temp);
    }
}

