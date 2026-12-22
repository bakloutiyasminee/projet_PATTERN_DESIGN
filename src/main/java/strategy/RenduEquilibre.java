package strategy;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;
import model.Caisse;
import model.Monnaie;
import model.Piece;

/**
 * Rend à chaque étape la pièce dont il reste le plus grand nombre en caisse,
 * afin de ne vider aucun type de pièce. À égalité, la plus grande pièce est choisie.
 */
public class RenduEquilibre implements RenduMonnaieStrategy {

    private final Caisse caisse;

    public RenduEquilibre(Caisse caisse) {
        this.caisse = caisse;
    }

    @Override
    public String getNom() {
        return "Équilibré (préserve la réserve)";
    }

    @Override
    public Monnaie calculerRendu(BigDecimal montant) {
        Map<Piece, Integer> restantes = caisse.getPieces();
        VerificateurRendu.exigerRealisable(montant, restantes);
        Map<Piece, Integer> rendu = new EnumMap<>(Piece.class);
        BigDecimal reste = montant;
        while (reste.signum() > 0) {
            Piece piece = pieceLaPlusAbondante(reste, restantes);
            restantes.merge(piece, -1, Integer::sum);
            rendu.merge(piece, 1, Integer::sum);
            reste = reste.subtract(piece.getValeur());
        }
        return new Monnaie(rendu);
    }

    private Piece pieceLaPlusAbondante(BigDecimal reste, Map<Piece, Integer> restantes) {
        return Arrays.stream(Piece.values())
                .filter(piece -> VerificateurRendu.peutRendre(piece, reste, restantes))
                .max(Comparator.<Piece>comparingInt(restantes::get).thenComparing(Piece::getValeur))
                .orElseThrow();
    }
}
