package model;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

/** Ensemble de pièces remises au client. */
public record Monnaie(Map<Piece, Integer> pieces) {

    public static final Monnaie VIDE = new Monnaie(Map.of());

    public Monnaie {
        pieces = Map.copyOf(pieces);
    }

    /** Le total est toujours déduit des pièces : il ne peut pas les contredire. */
    public BigDecimal total() {
        return pieces.entrySet().stream()
                .map(e -> e.getKey().getValeur().multiply(BigDecimal.valueOf(e.getValue())))
                .reduce(Montants.ZERO, BigDecimal::add);
    }

    /** Exemple : « 1 x 0,50 DT + 1 x 0,20 DT ». */
    public String detail() {
        return pieces.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getValue() + " x " + Montants.formater(e.getKey().getValeur()))
                .collect(Collectors.joining(" + "));
    }
}
