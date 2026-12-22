package model;

import exception.OperationImpossibleException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Commande d'un client : une boisson, ses options, son prix et son statut. */
public class Commande {

    private final List<String> options = new ArrayList<>();
    private Boisson boisson;
    private BigDecimal prixTotal;
    private StatutCommande statut = StatutCommande.EN_COURS;

    public Commande(Boisson boisson) {
        this.boisson = boisson;
        calculerTotal();
    }

    /** Remplace la boisson par sa version décorée et recalcule le prix ; une option ne s'ajoute qu'une fois. */
    public void ajouterOption(String option, Boisson boissonDecoree) {
        exigerStatut(StatutCommande.EN_COURS);
        if (options.contains(option)) {
            throw new OperationImpossibleException("l'option " + option + " est déjà ajoutée.");
        }
        options.add(option);
        boisson = boissonDecoree;
        calculerTotal();
    }

    public void confirmer() {
        changerStatut(StatutCommande.EN_COURS, StatutCommande.CONFIRMEE);
    }

    public void marquerDistribuee() {
        changerStatut(StatutCommande.CONFIRMEE, StatutCommande.DISTRIBUEE);
    }

    /** Une commande peut être annulée tant que la boisson n'a pas été distribuée. */
    public void annuler() {
        if (statut == StatutCommande.DISTRIBUEE) {
            throw new OperationImpossibleException("la boisson a déjà été distribuée.");
        }
        statut = StatutCommande.ANNULEE;
    }

    public Boisson getBoisson() {
        return boisson;
    }

    public List<String> getOptions() {
        return List.copyOf(options);
    }

    public BigDecimal getPrixTotal() {
        return prixTotal;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    private void calculerTotal() {
        prixTotal = boisson.getPrix();
    }

    private void changerStatut(StatutCommande attendu, StatutCommande nouveau) {
        exigerStatut(attendu);
        statut = nouveau;
    }

    private void exigerStatut(StatutCommande attendu) {
        if (statut != attendu) {
            throw new OperationImpossibleException("la commande est " + statut + ".");
        }
    }
}
