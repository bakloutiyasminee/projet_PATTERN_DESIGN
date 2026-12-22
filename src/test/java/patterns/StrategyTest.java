package patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exception.MonnaieIndisponibleException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import model.Caisse;
import model.Monnaie;
import model.Piece;
import org.junit.jupiter.api.Test;
import strategy.RenduEquilibre;
import strategy.RenduGlouton;
import strategy.RenduMonnaieStrategy;

class StrategyTest {

    private static BigDecimal dt(String montant) {
        return new BigDecimal(montant);
    }

    private static List<RenduMonnaieStrategy> strategies(Caisse caisse) {
        return List.of(new RenduGlouton(caisse), new RenduEquilibre(caisse));
    }

    @Test
    void lesDeuxStrategiesRendentExactement080() {
        for (RenduMonnaieStrategy strategie : strategies(new Caisse())) {
            assertEquals(dt("0.80"), strategie.calculerRendu(dt("0.80")).total());
        }
    }

    @Test
    void leGloutonPrivilegieLesGrandesPieces() {
        Monnaie rendu = new RenduGlouton(new Caisse()).calculerRendu(dt("8.80"));
        assertEquals(Map.of(Piece.CINQ_DINARS, 1, Piece.DEUX_DINARS, 1, Piece.UN_DINAR, 1,
                Piece.CINQ_CENTS_MILLIMES, 1, Piece.DEUX_CENTS_MILLIMES, 1, Piece.CENT_MILLIMES, 1), rendu.pieces());
    }

    @Test
    void lEquilibreEpargneUnePieceRare() {
        Caisse caisse = new Caisse(Map.of(Piece.UN_DINAR, 1, Piece.CINQ_CENTS_MILLIMES, 10));
        assertEquals(Map.of(Piece.UN_DINAR, 1), new RenduGlouton(caisse).calculerRendu(dt("1.00")).pieces());
        assertEquals(Map.of(Piece.CINQ_CENTS_MILLIMES, 2),
                new RenduEquilibre(caisse).calculerRendu(dt("1.00")).pieces());
    }

    @Test
    void leGloutonNeSeBloquePasQuandUnePetitePieceManque() {
        Caisse caisse = new Caisse(Map.of(Piece.CINQ_CENTS_MILLIMES, 1, Piece.DEUX_CENTS_MILLIMES, 3));
        assertEquals(Map.of(Piece.DEUX_CENTS_MILLIMES, 3),
                new RenduGlouton(caisse).calculerRendu(dt("0.60")).pieces());
    }

    @Test
    void refuseUnRenduImpossible() {
        for (RenduMonnaieStrategy strategie : strategies(new Caisse(Map.of(Piece.CINQ_DINARS, 3)))) {
            assertThrows(MonnaieIndisponibleException.class, () -> strategie.calculerRendu(dt("0.80")));
        }
    }

    @Test
    void neRendRienPourUnMontantNul() {
        for (RenduMonnaieStrategy strategie : strategies(new Caisse())) {
            assertTrue(strategie.calculerRendu(dt("0.00")).pieces().isEmpty());
        }
    }

    /** 2 000 caisses aléatoires : rendu exact, jamais plus de pièces que disponible, caisse inchangée. */
    @Test
    void toujoursExactEtDansLaLimiteDuStock() {
        Random hasard = new Random(42);
        int reussis = 0;
        for (int i = 0; i < 2000; i++) {
            Map<Piece, Integer> contenu = new HashMap<>();
            for (Piece piece : Piece.values()) {
                contenu.put(piece, hasard.nextInt(4));
            }
            Caisse caisse = new Caisse(contenu);
            BigDecimal montant = dt("0.05").multiply(BigDecimal.valueOf(hasard.nextInt(200)));
            int nombreDeReussites = 0;
            for (RenduMonnaieStrategy strategie : strategies(caisse)) {
                try {
                    Monnaie rendu = strategie.calculerRendu(montant);
                    assertEquals(0, montant.compareTo(rendu.total()));
                    rendu.pieces().forEach((piece, nombre) -> assertTrue(nombre <= contenu.get(piece)));
                    nombreDeReussites++;
                } catch (MonnaieIndisponibleException e) {
                    assertTrue(estImpossible(montant, contenu, 0), "refus injustifié de " + montant);
                }
            }
            assertTrue(nombreDeReussites != 1, "les deux stratégies doivent réussir ou refuser ensemble");
            assertEquals(contenu, caisse.getPieces());
            reussis += nombreDeReussites;
        }
        assertTrue(reussis > 500);
    }

    /** Recherche exhaustive indépendante servant de référence. */
    private static boolean estImpossible(BigDecimal reste, Map<Piece, Integer> contenu, int rang) {
        if (reste.signum() == 0) {
            return false;
        }
        if (reste.signum() < 0 || rang == Piece.values().length) {
            return true;
        }
        Piece piece = Piece.values()[rang];
        for (int n = 0; n <= contenu.get(piece); n++) {
            BigDecimal apres = reste.subtract(piece.getValeur().multiply(BigDecimal.valueOf(n)));
            if (!estImpossible(apres, contenu, rang + 1)) {
                return false;
            }
        }
        return true;
    }
}
