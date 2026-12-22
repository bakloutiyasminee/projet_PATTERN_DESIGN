package maintenance;

import core.Distributeur;
import exception.OperationImpossibleException;
import exception.SaisieInvalideException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Caisse;
import model.Monnaie;

/** Opérations du technicien. Les interventions exigent que la machine soit hors service. */
public class GestionMaintenance {

    private final Distributeur distributeur;
    private final Diagnostic diagnostic;
    private final Caisse caisse;
    private final CompteurEntretien compteur;
    private final List<Intervention> journal = new ArrayList<>();

    public GestionMaintenance(Distributeur distributeur, Diagnostic diagnostic,
                              Caisse caisse, CompteurEntretien compteur) {
        this.distributeur = distributeur;
        this.diagnostic = diagnostic;
        this.caisse = caisse;
        this.compteur = compteur;
    }

    public String consulterEtat() {
        return distributeur.getEtat().getNom();
    }

    /** Contrôle complet, sans trace dans le journal. */
    public List<Controle> consulterControles() {
        return diagnostic.effectuer();
    }

    /** Points du diagnostic qui demandent une action. */
    public List<Controle> consulterAlertes() {
        return diagnostic.effectuer().stream().filter(c -> c.niveau() != Niveau.OK).toList();
    }

    /** Lance un diagnostic, l'inscrit au journal et renvoie les alertes trouvées. */
    public List<Controle> diagnostiquer() {
        List<Controle> alertes = consulterAlertes();
        noter("Diagnostic : " + alertes.size() + " alerte(s)");
        return alertes;
    }

    /** Renvoie le crédit remboursé au client éventuellement présent. */
    public Monnaie mettreHorsService() {
        Monnaie remboursement = distributeur.mettreHorsService();
        noter("Mise hors service");
        return remboursement;
    }

    public Monnaie declarerPanne(String description) {
        if (description == null || description.isBlank()) {
            throw new SaisieInvalideException("Décrivez la panne avant de la déclarer.");
        }
        Monnaie remboursement = distributeur.declarerPanne(description.strip());
        noter("Panne déclarée : " + description.strip());
        return remboursement;
    }

    public void reparerPannes() {
        exigerHorsService();
        if (distributeur.getPannes().isEmpty()) {
            throw new OperationImpossibleException("aucune panne à réparer.");
        }
        distributeur.reparerPannes();
        noter("Pannes réparées");
    }

    public void nettoyer() {
        exigerHorsService();
        compteur.remettreAZero();
        noter("Nettoyage effectué");
    }

    public void rechargerMonnaie() {
        exigerHorsService();
        caisse.recharger();
        noter("Réserve de monnaie rechargée");
    }

    /** La remise en service est refusée tant qu'un contrôle est bloquant. */
    public void remettreEnService() {
        boolean bloquee = diagnostic.effectuer().stream().anyMatch(c -> c.niveau() == Niveau.BLOQUANT);
        if (bloquee) {
            throw new OperationImpossibleException("réparez les pannes avant la remise en service.");
        }
        distributeur.remettreEnService();
        noter("Remise en service après vérification");
    }

    public List<Intervention> consulterJournal() {
        return List.copyOf(journal);
    }

    private void exigerHorsService() {
        if (!distributeur.estHorsService()) {
            throw new OperationImpossibleException("mettez d'abord la machine hors service.");
        }
    }

    private void noter(String description) {
        journal.add(new Intervention(LocalDateTime.now(), description));
    }
}
