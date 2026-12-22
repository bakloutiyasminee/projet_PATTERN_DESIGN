package strategy;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import model.Caisse;
import model.Monnaie;
import model.Piece;

/**
 * Rend toujours la plus grosse pièce possible.
 * Une grosse pièce n'est écartée que si elle empêcherait de finir le rendu exact
 * (0,60 DT sans pièce de 0,10 : trois pièces de 0,20 au lieu de 0,50).
 */
public class RenduGlouton implements RenduMonnaieStrategy {

    private final Caisse caisse;

    public RenduGlouton(Caisse caisse) {
        this.caisse = caisse;
    }

    @Override
    public String getNom() {
        return "Glouton (grandes pièces d'abord)";
    }

    @Override
    public Monnaie calculerRendu(BigDecimal montant) {
        Map<Piece, Integer> restantes = caisse.getPieces();
        VerificateurRendu.exigerRealisable(montant, restantes);
        Map<Piece, Integer> rendu = new EnumMap<>(Piece.class);
        BigDecimal reste = montant;
        for (Piece piece : Piece.values()) {
            while (VerificateurRendu.peutRendre(piece, reste, restantes)) {
                restantes.merge(piece, -1, Integer::sum);
                rendu.merge(piece, 1, Integer::sum);
                reste = reste.subtract(piece.getValeur());
            }
        }
        return new Monnaie(rendu);
    }
}
