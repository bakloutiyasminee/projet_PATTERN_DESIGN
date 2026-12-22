package state;

import java.math.BigDecimal;
import model.Monnaie;

/** Un crédit est disponible : le client peut choisir, personnaliser, confirmer ou annuler. */
public class ArgentInsere implements EtatDistributeur {

    private final ContexteDistributeur contexte;

    public ArgentInsere(ContexteDistributeur contexte) {
        this.contexte = contexte;
    }

    @Override
    public String getNom() {
        return "Argent inséré";
    }

    @Override
    public void insererArgent(BigDecimal montant) {
        contexte.crediter(montant);
    }

    @Override
    public void choisirBoisson(String nom) {
        contexte.selectionnerBoisson(nom);
    }

    @Override
    public void ajouterOption(String option) {
        contexte.personnaliser(option);
    }

    @Override
    public void confirmer() {
        contexte.confirmerCommande();
        contexte.changerEtat(new Distribution(contexte));
    }

    @Override
    public Monnaie annuler() {
        Monnaie remboursement = contexte.rembourser();
        contexte.changerEtat(new EnAttente(contexte));
        return remboursement;
    }

    /** Le client est remboursé avant l'arrêt de la machine. */
    @Override
    public Monnaie mettreHorsService() {
        Monnaie remboursement = contexte.rembourser();
        contexte.changerEtat(new HorsService(contexte));
        return remboursement;
    }
}
