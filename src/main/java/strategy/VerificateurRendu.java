package strategy;

import exception.MonnaieIndisponibleException;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import model.Piece;

/** Indique si un montant peut être composé exactement avec un nombre limité de pièces. */
final class VerificateurRendu {

    private VerificateurRendu() {
    }

    static void exigerRealisable(BigDecimal montant, Map<Piece, Integer> disponibles) {
        if (!estRealisable(montant, disponibles)) {
            throw new MonnaieIndisponibleException(montant);
        }
    }

    /** Vrai si l'on peut rendre cette pièce tout en gardant la possibilité de finir le rendu exact. */
    static boolean peutRendre(Piece piece, BigDecimal reste, Map<Piece, Integer> disponibles) {
        if (disponibles.get(piece) == 0 || piece.getValeur().compareTo(reste) > 0) {
            return false;
        }
        Map<Piece, Integer> apres = new EnumMap<>(disponibles);
        apres.merge(piece, -1, Integer::sum);
        return estRealisable(reste.subtract(piece.getValeur()), apres);
    }

    /**
     * On marque, pièce après pièce, tous les totaux que l'on sait composer.
     * Les totaux sont comptés en unités de 0,05 DT.
     */
    private static boolean estRealisable(BigDecimal montant, Map<Piece, Integer> disponibles) {
        int cible = Piece.enUnites(montant);
        boolean[] atteignable = new boolean[cible + 1];
        atteignable[0] = true;
        disponibles.forEach((piece, nombre) -> ajouterPiece(atteignable, Piece.enUnites(piece.getValeur()), nombre));
        return atteignable[cible];
    }

    private static void ajouterPiece(boolean[] atteignable, int valeur, int nombre) {
        for (int total = atteignable.length - 1; total >= valeur; total--) {
            for (int n = 1; n <= nombre && n * valeur <= total && !atteignable[total]; n++) {
                atteignable[total] = atteignable[total - n * valeur];
            }
        }
    }
}
