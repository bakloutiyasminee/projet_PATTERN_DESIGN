package model;

import exception.SaisieInvalideException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Règles communes à tous les montants : validation et affichage. */
public final class Montants {

    public static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal PLAFOND = new BigDecimal("1000.00");

    private Montants() {
    }

    /** Vérifie qu'un montant est positif et payable avec les pièces de la machine, puis le met à 2 décimales. */
    public static BigDecimal valider(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) {
            throw new SaisieInvalideException("Montant invalide : il doit être supérieur à zéro.");
        }
        if (montant.compareTo(PLAFOND) > 0) {
            throw new SaisieInvalideException("Montant invalide : il est trop élevé.");
        }
        BigDecimal pas = Piece.plusPetite().getValeur();
        if (montant.remainder(pas).signum() != 0) {
            throw new SaisieInvalideException(
                    "Montant invalide : il doit être un multiple de " + formater(pas) + ".");
        }
        return montant.setScale(2, RoundingMode.UNNECESSARY);
    }

    /** Exemple : 1.50 devient « 1,50 DT ». */
    public static String formater(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',') + " DT";
    }
}
