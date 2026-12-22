package state;

import exception.DistributeurException;
import exception.OperationImpossibleException;
import java.math.BigDecimal;
import model.Monnaie;
import model.Recu;

/**
 * Pattern State : toute opération est refusée par défaut.
 * Chaque état ne redéfinit que les opérations qu'il autorise.
 */
public interface EtatDistributeur {

    String getNom();

    /** Construit l'erreur correspondant à une opération interdite dans cet état. */
    default DistributeurException refus(String operation) {
        return new OperationImpossibleException(operation + " (état : " + getNom() + ").");
    }

    default void insererArgent(BigDecimal montant) {
        throw refus("insertion d'argent refusée");
    }

    default void choisirBoisson(String nom) {
        throw refus("choix d'une boisson refusé");
    }

    default void ajouterOption(String option) {
        throw refus("personnalisation refusée");
    }

    default void confirmer() {
        throw refus("confirmation refusée");
    }

    default Monnaie annuler() {
        throw refus("annulation refusée");
    }

    default Recu terminerDistribution() {
        throw refus("aucune distribution en cours");
    }

    default Monnaie interrompreDistribution() {
        throw refus("aucune distribution en cours");
    }

    default Monnaie mettreHorsService() {
        throw refus("mise hors service refusée");
    }

    default void remettreEnService() {
        throw new OperationImpossibleException("la machine est déjà en service.");
    }
}
