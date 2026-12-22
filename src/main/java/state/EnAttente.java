package state;

import exception.DistributeurException;
import exception.OperationImpossibleException;
import java.math.BigDecimal;
import model.Monnaie;

/** Aucun crédit : seules la consultation et l'insertion d'argent sont possibles. */
public class EnAttente implements EtatDistributeur {

    private final ContexteDistributeur contexte;

    public EnAttente(ContexteDistributeur contexte) {
        this.contexte = contexte;
    }

    @Override
    public String getNom() {
        return "En attente";
    }

    @Override
    public DistributeurException refus(String operation) {
        return new OperationImpossibleException(operation + ", aucun argent n'a été inséré.");
    }

    @Override
    public void insererArgent(BigDecimal montant) {
        contexte.crediter(montant);
        contexte.changerEtat(new ArgentInsere(contexte));
    }

    @Override
    public Monnaie mettreHorsService() {
        contexte.changerEtat(new HorsService(contexte));
        return Monnaie.VIDE;
    }
}
