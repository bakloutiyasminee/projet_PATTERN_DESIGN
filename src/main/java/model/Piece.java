package model;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

/**
 * Pièces tunisiennes acceptées et rendues par la machine, de la plus grande à la plus petite.
 * Les pièces de 10 et 20 millimes, inutiles pour les prix pratiqués, ne sont pas gérées.
 */
public enum Piece {
    CINQ_DINARS("5.00"),
    DEUX_DINARS("2.00"),
    UN_DINAR("1.00"),
    CINQ_CENTS_MILLIMES("0.50"),
    DEUX_CENTS_MILLIMES("0.20"),
    CENT_MILLIMES("0.10"),
    CINQUANTE_MILLIMES("0.05");

    private final BigDecimal valeur;

    Piece(String valeur) {
        this.valeur = new BigDecimal(valeur);
    }

    public BigDecimal getValeur() {
        return valeur;
    }

    public static Piece plusPetite() {
        return CINQUANTE_MILLIMES;
    }

    /** Convertit un montant valide en nombre de plus petites pièces (0,80 DT = 16 unités de 0,05 DT). */
    public static int enUnites(BigDecimal montant) {
        return montant.divide(plusPetite().valeur).intValueExact();
    }

    /** Pièces introduites par le client pour atteindre le montant (3 DT = 2 DT + 1 DT). */
    public static Map<Piece, Integer> decomposer(BigDecimal montant) {
        Map<Piece, Integer> pieces = new EnumMap<>(Piece.class);
        BigDecimal reste = montant;
        for (Piece piece : values()) {
            int nombre = reste.divideToIntegralValue(piece.valeur).intValueExact();
            if (nombre > 0) {
                pieces.put(piece, nombre);
                reste = reste.subtract(piece.valeur.multiply(BigDecimal.valueOf(nombre)));
            }
        }
        return pieces;
    }
}
