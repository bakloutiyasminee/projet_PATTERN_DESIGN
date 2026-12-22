package core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exception.CreditInsuffisantException;
import exception.SaisieInvalideException;
import java.math.BigDecimal;
import java.util.Map;
import model.Caisse;
import model.Monnaie;
import model.Montants;
import org.junit.jupiter.api.Test;
import strategy.RenduGlouton;

class PaiementTest {

    private final Caisse caisse = new Caisse(Map.of());
    private final Paiement paiement = new Paiement(caisse);

    private static BigDecimal dt(String montant) {
        return new BigDecimal(montant);
    }

    @Test
    void cumuleLesInsertions() {
        paiement.inserer(dt("2"));
        paiement.inserer(dt("0.50"));
        assertEquals(dt("2.50"), paiement.getCredit());
        assertTrue(paiement.estSuffisant(dt("2.50")));
        assertFalse(paiement.estSuffisant(dt("2.55")));
    }

    @Test
    void limiteLeCreditSansPerdreLePrecedent() {
        paiement.inserer(dt("20"));
        assertThrows(SaisieInvalideException.class, () -> paiement.inserer(dt("0.05")));
        assertEquals(dt("20.00"), paiement.getCredit());
        assertEquals(dt("20.00"), new Monnaie(caisse.getPieces()).total());
    }

    @Test
    void refuseUnDebitSuperieurAuCredit() {
        paiement.inserer(dt("1"));
        assertThrows(CreditInsuffisantException.class, () -> paiement.debiter(dt("1.50")));
        assertEquals(dt("1.00"), paiement.getCredit());
    }

    @Test
    void rembourseMemeSiLaCaisseEtaitVide() {
        paiement.inserer(dt("3.85"));
        assertEquals(dt("3.85"), paiement.rembourser().total());
        assertEquals(Montants.ZERO, paiement.getCredit());
        assertEquals(Montants.ZERO, new Monnaie(caisse.getPieces()).total());
    }

    @Test
    void debiteEtRendLaMonnaie() {
        caisse.recharger();
        BigDecimal avant = new Monnaie(caisse.getPieces()).total();
        paiement.inserer(dt("3"));
        Monnaie monnaie = paiement.calculerMonnaie(dt("2.20"), new RenduGlouton(caisse));
        paiement.debiter(dt("2.20"));
        paiement.rendreMonnaie(monnaie);
        assertEquals(dt("0.80"), monnaie.total());
        assertEquals(Montants.ZERO, paiement.getCredit());
        assertEquals(avant.add(dt("2.20")), new Monnaie(caisse.getPieces()).total());
    }
}
