package exception;

import java.math.BigDecimal;
import model.Montants;

public class CreditInsuffisantException extends DistributeurException {

    public CreditInsuffisantException(BigDecimal prix, BigDecimal credit) {
        super("Crédit insuffisant : le prix est de " + Montants.formater(prix)
                + ", il manque " + Montants.formater(prix.subtract(credit)) + ".");
    }
}
