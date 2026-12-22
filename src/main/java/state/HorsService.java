package state;

import exception.DistributeurException;
import exception.MachineHorsServiceException;

/** Machine arrêtée : seule la remise en service est possible. */
public class HorsService implements EtatDistributeur {

    private final ContexteDistributeur contexte;

    public HorsService(ContexteDistributeur contexte) {
        this.contexte = contexte;
    }

    @Override
    public String getNom() {
        return "Hors service";
    }

    @Override
    public DistributeurException refus(String operation) {
        return new MachineHorsServiceException(operation + ".");
    }

    @Override
    public void remettreEnService() {
        contexte.changerEtat(new EnAttente(contexte));
    }
}
