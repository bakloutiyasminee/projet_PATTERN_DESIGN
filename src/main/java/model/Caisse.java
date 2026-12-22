package model;

import exception.MonnaieIndisponibleException;
import java.util.EnumMap;
import java.util.Map;

/** Réserve de pièces de la machine : reçoit les paiements et fournit la monnaie. */
public class Caisse {

    public static final int NIVEAU_INITIAL = 20;

    private final Map<Piece, Integer> pieces = new EnumMap<>(Piece.class);

    public Caisse() {
        recharger();
    }

    public Caisse(Map<Piece, Integer> contenu) {
        for (Piece piece : Piece.values()) {
            pieces.put(piece, contenu.getOrDefault(piece, 0));
        }
    }

    /** Complète chaque type de pièce jusqu'au niveau initial. */
    public final synchronized void recharger() {
        for (Piece piece : Piece.values()) {
            pieces.merge(piece, NIVEAU_INITIAL, Math::max);
        }
    }

    public synchronized void deposer(Map<Piece, Integer> depot) {
        depot.forEach((piece, nombre) -> pieces.merge(piece, nombre, Integer::sum));
    }

    /** Retire toutes les pièces demandées, ou aucune si l'une d'elles manque. */
    public synchronized void retirer(Monnaie monnaie) {
        boolean suffisant = monnaie.pieces().entrySet().stream()
                .allMatch(e -> pieces.get(e.getKey()) >= e.getValue());
        if (!suffisant) {
            throw new MonnaieIndisponibleException(monnaie.total());
        }
        monnaie.pieces().forEach((piece, nombre) -> pieces.merge(piece, -nombre, Integer::sum));
    }

    /** Copie du contenu, de la plus grande pièce à la plus petite. */
    public synchronized Map<Piece, Integer> getPieces() {
        return new EnumMap<>(pieces);
    }
}
