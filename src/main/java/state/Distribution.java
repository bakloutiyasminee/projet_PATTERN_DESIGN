package state;

import model.Monnaie;
import model.Recu;

/** Boisson en préparation : toute action du client ou du technicien est refusée jusqu'à la fin. */
public class Distribution implements EtatDistributeur {

    private final ContexteDistributeur contexte;

    public Distribution(ContexteDistributeur contexte) {
        this.contexte = contexte;
    }

    @Override
    public String getNom() {
        return "Distribution";
    }

    @Override
    public Recu terminerDistribution() {
        Recu recu = contexte.livrerCommande();
        contexte.changerEtat(new EnAttente(contexte));
        return recu;
    }

    /** Incident pendant la préparation : le client est remboursé et la machine s'arrête. */
    @Override
    public Monnaie interrompreDistribution() {
        Monnaie remboursement = contexte.rembourser();
        contexte.changerEtat(new HorsService(contexte));
        return remboursement;
    }
}
