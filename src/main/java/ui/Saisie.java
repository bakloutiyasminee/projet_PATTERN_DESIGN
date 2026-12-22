package ui;

import exception.SaisieInvalideException;
import java.math.BigDecimal;

/** Conversion du texte saisi ; les règles métier sont vérifiées par le backend. */
final class Saisie {

    private Saisie() {
    }

    static BigDecimal montant(String texte) {
        String nettoye = texte.strip().replace(',', '.');
        if (!nettoye.matches("-?\\d{1,9}(\\.\\d{1,3})?")) {
            throw new SaisieInvalideException("Montant invalide : saisissez un nombre, par exemple 1,50.");
        }
        return new BigDecimal(nettoye);
    }

    static int quantite(String texte) {
        String nettoye = texte.strip();
        if (!nettoye.matches("-?\\d{1,9}")) {
            throw new SaisieInvalideException("Quantité invalide : saisissez un nombre entier, par exemple 10.");
        }
        return Integer.parseInt(nettoye);
    }
}
