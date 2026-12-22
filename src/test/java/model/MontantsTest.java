package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import exception.SaisieInvalideException;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class MontantsTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-1", "0.03", "1.505", "1000.05", "1E+999999999"})
    void refuseLesMontantsInvalides(BigDecimal montant) {
        assertThrows(SaisieInvalideException.class, () -> Montants.valider(montant));
    }

    @Test
    void normaliseEtFormate() {
        assertEquals(new BigDecimal("3.00"), Montants.valider(new BigDecimal("3")));
        assertEquals("1,50 DT", Montants.formater(new BigDecimal("1.5")));
    }

    @Test
    void decomposeUnMontantEnPieces() {
        Map<Piece, Integer> pieces = Piece.decomposer(new BigDecimal("3.85"));

        assertEquals(new BigDecimal("3.85"), new Monnaie(pieces).total());
        assertEquals("1 x 2,00 DT + 1 x 1,00 DT + 1 x 0,50 DT + 1 x 0,20 DT + 1 x 0,10 DT + 1 x 0,05 DT",
                new Monnaie(pieces).detail());
    }
}
