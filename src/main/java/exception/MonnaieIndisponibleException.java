package exception;

import java.math.BigDecimal;
import model.Montants;

public class MonnaieIndisponibleException extends DistributeurException {

    public MonnaieIndisponibleException(BigDecimal montant) {
        super("Monnaie indisponible : la machine ne peut pas rendre exactement "
                + Montants.formater(montant) + ". Ajoutez l'appoint ou annulez la commande.");
    }
}
