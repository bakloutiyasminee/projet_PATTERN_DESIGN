package core;

import exception.BoissonIndisponibleException;
import exception.IngredientEpuiseException;
import exception.MachineHorsServiceException;
import exception.OperationImpossibleException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.ArticleMenu;
import model.Boisson;
import model.Commande;
import model.Monnaie;
import model.Montants;
import model.Recu;
import model.Vente;
import state.ContexteDistributeur;
import state.EnAttente;
import state.EtatDistributeur;
import state.HorsService;
import strategy.RenduMonnaieStrategy;

/**
 * Cœur de la machine. Chaque opération est confiée à l'état courant (pattern State),
 * qui la refuse ou l'exécute à l'aide des actions de {@link Actions}.
 */
public class Distributeur {

    private final Stock stock;
    private final Catalogue catalogue;
    private final Paiement paiement;
    private final Preparation preparation;
    private final List<String> pannes = new ArrayList<>();
    private RenduMonnaieStrategy strategie;
    private EtatDistributeur etat;
    private Commande commande;

    public Distributeur(Stock stock, Catalogue catalogue, Paiement paiement,
                        RenduMonnaieStrategy strategie, Preparation preparation) {
        this.stock = stock;
        this.catalogue = catalogue;
        this.paiement = paiement;
        this.strategie = strategie;
        this.preparation = preparation;
        this.etat = new EnAttente(new Actions());
    }

    // ----- Consultation : possible dans tous les états -----

    public List<ArticleMenu> consulterBoissons() {
        return catalogue.getBoissons().stream()
                .map(b -> new ArticleMenu(b.getNom(), b.getDescription(), b.getPrix(), realisable(b)))
                .toList();
    }

    /** Une option est disponible si au moins une boisson peut actuellement la recevoir. */
    public List<ArticleMenu> consulterOptions() {
        return catalogue.getOptions().stream()
                .map(option -> new ArticleMenu(option, option, catalogue.prixDe(option),
                        catalogue.getBoissons().stream().anyMatch(b -> realisable(catalogue.decorer(b, option)))))
                .toList();
    }

    public synchronized BigDecimal getCredit() {
        return paiement.getCredit();
    }

    public synchronized Optional<Commande> getCommande() {
        return Optional.ofNullable(commande);
    }

    public synchronized EtatDistributeur getEtat() {
        return etat;
    }

    public synchronized boolean estHorsService() {
        return etat instanceof HorsService;
    }

    // ----- Opérations du client -----

    public synchronized void insererArgent(BigDecimal montant) {
        etat.insererArgent(montant);
    }

    public synchronized void choisirBoisson(String nom) {
        etat.choisirBoisson(nom);
    }

    public synchronized void ajouterOption(String option) {
        etat.ajouterOption(option);
    }

    public synchronized Monnaie annuler() {
        return etat.annuler();
    }

    /**
     * Confirme, prépare et distribue la commande.
     * Le verrou est libéré pendant la préparation : les autres opérations reçoivent
     * alors immédiatement le refus de l'état Distribution au lieu d'attendre.
     */
    public Recu valider() {
        Boisson boisson;
        synchronized (this) {
            etat.confirmer();
            boisson = commande.getBoisson();
        }
        try {
            preparation.preparer(boisson);
            return terminer();
        } catch (RuntimeException e) {
            throw arreterApresIncident(e);
        }
    }

    private synchronized Recu terminer() {
        return etat.terminerDistribution();
    }

    private synchronized MachineHorsServiceException arreterApresIncident(RuntimeException cause) {
        Monnaie remboursement = etat.interrompreDistribution();
        pannes.add("Échec de la préparation : " + cause.getMessage());
        return new MachineHorsServiceException("incident pendant la préparation, "
                + Montants.formater(remboursement.total()) + " remboursés.");
    }

    // ----- Opérations du technicien et de l'administrateur -----

    public synchronized Monnaie mettreHorsService() {
        return etat.mettreHorsService();
    }

    public synchronized void remettreEnService() {
        etat.remettreEnService();
    }

    /** Enregistre une panne et arrête la machine si elle était en service. */
    public synchronized Monnaie declarerPanne(String description) {
        Monnaie remboursement = estHorsService() ? Monnaie.VIDE : etat.mettreHorsService();
        pannes.add(description);
        return remboursement;
    }

    public synchronized List<String> getPannes() {
        return List.copyOf(pannes);
    }

    public synchronized void reparerPannes() {
        pannes.clear();
    }

    public synchronized void setStrategie(RenduMonnaieStrategy strategie) {
        this.strategie = strategie;
    }

    public synchronized RenduMonnaieStrategy getStrategie() {
        return strategie;
    }

    private boolean realisable(Boisson boisson) {
        return stock.premierManquant(boisson.getIngredients()).isEmpty();
    }

    /** Actions réservées aux états : elles ne sont pas accessibles depuis l'extérieur de la machine. */
    private final class Actions implements ContexteDistributeur {

        @Override
        public void crediter(BigDecimal montant) {
            paiement.inserer(montant);
        }

        @Override
        public void selectionnerBoisson(String nom) {
            Boisson boisson = catalogue.creerBoisson(nom);
            if (!stock.disponible(nom)) {
                throw new BoissonIndisponibleException(nom);
            }
            exigerIngredients(boisson);
            paiement.exigerSuffisant(boisson.getPrix());
            commande = new Commande(boisson);
        }

        @Override
        public void personnaliser(String option) {
            exigerCommande();
            Boisson decoree = catalogue.decorer(commande.getBoisson(), option);
            exigerIngredients(decoree);
            commande.ajouterOption(option, decoree);
        }

        @Override
        public void confirmerCommande() {
            exigerCommande();
            exigerIngredients(commande.getBoisson());
            paiement.calculerMonnaie(commande.getPrixTotal(), strategie);
            commande.confirmer();
        }

        /** Tout ce qui peut échouer est exécuté avant le débit : aucune perte d'argent possible. */
        @Override
        public Recu livrerCommande() {
            Boisson boisson = commande.getBoisson();
            BigDecimal prix = commande.getPrixTotal();
            Monnaie monnaie = paiement.calculerMonnaie(prix, strategie);
            Vente vente = new Vente(LocalDateTime.now(), boisson.getNom(), boisson.getDescription(), prix);
            stock.retirerPourVente(boisson.getIngredients(), vente);
            paiement.debiter(prix);
            paiement.rendreMonnaie(monnaie);
            commande.marquerDistribuee();
            commande = null;
            return new Recu(vente, monnaie);
        }

        @Override
        public Monnaie rembourser() {
            getCommande().ifPresent(Commande::annuler);
            commande = null;
            return paiement.rembourser();
        }

        @Override
        public void changerEtat(EtatDistributeur nouvelEtat) {
            etat = nouvelEtat;
        }

        private void exigerCommande() {
            if (commande == null) {
                throw new OperationImpossibleException("choisissez d'abord une boisson.");
            }
        }

        private void exigerIngredients(Boisson boisson) {
            stock.premierManquant(boisson.getIngredients()).ifPresent(nom -> {
                throw new IngredientEpuiseException(nom);
            });
        }
    }
}
