package facade;

import admin.GestionPrix;
import admin.GestionStock;
import admin.GestionVentes;
import core.Catalogue;
import core.Distributeur;
import core.Paiement;
import core.Preparation;
import core.Stock;
import exception.SaisieInvalideException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import maintenance.CompteurEntretien;
import maintenance.Diagnostic;
import maintenance.GestionMaintenance;
import model.ArticleMenu;
import model.Caisse;
import model.Monnaie;
import model.Piece;
import model.Recu;
import model.Tarifs;
import observer.AlerteStock;
import observer.Comptabilite;
import strategy.RenduEquilibre;
import strategy.RenduGlouton;
import strategy.RenduMonnaieStrategy;

/**
 * Pattern Facade : point d'entrée unique de l'interface graphique.
 * Elle assemble les composants, puis délègue chaque demande à la classe responsable.
 */
public class DistributeurFacade {

    private final Caisse caisse = new Caisse();
    private final List<RenduMonnaieStrategy> strategies =
            List.of(new RenduGlouton(caisse), new RenduEquilibre(caisse));
    private final Distributeur distributeur;
    private final GestionStock gestionStock;
    private final GestionPrix gestionPrix;
    private final GestionVentes gestionVentes;
    private final GestionMaintenance gestionMaintenance;

    public DistributeurFacade(Preparation preparation) {
        Stock stock = Stock.getInstance();
        Tarifs tarifs = new Tarifs();
        AlerteStock alerteStock = new AlerteStock();
        Comptabilite comptabilite = new Comptabilite();
        CompteurEntretien compteur = new CompteurEntretien();
        stock.addListener(alerteStock);
        stock.addListener(comptabilite);
        stock.addListener(compteur);

        distributeur = new Distributeur(stock, new Catalogue(tarifs), new Paiement(caisse),
                strategies.get(0), preparation);
        gestionStock = new GestionStock(stock, alerteStock);
        gestionPrix = new GestionPrix(tarifs);
        gestionVentes = new GestionVentes(comptabilite);
        gestionMaintenance = new GestionMaintenance(distributeur,
                new Diagnostic(distributeur, caisse, alerteStock, compteur), caisse, compteur);
    }

    // ----- Client -----

    public List<ArticleMenu> afficherBoissons() {
        return distributeur.consulterBoissons();
    }

    public List<ArticleMenu> afficherOptions() {
        return distributeur.consulterOptions();
    }

    public void insererArgent(BigDecimal montant) {
        distributeur.insererArgent(montant);
    }

    /** Choisir de nouveau une boisson remplace la commande en cours et retire ses options. */
    public void choisirBoisson(String nom) {
        distributeur.choisirBoisson(nom);
    }

    public void ajouterOption(String option) {
        distributeur.ajouterOption(option);
    }

    /** Bloque pendant la préparation de la boisson : à appeler hors du thread graphique. */
    public Recu confirmerCommande() {
        return distributeur.valider();
    }

    public Monnaie annulerCommande() {
        return distributeur.annuler();
    }

    public BigDecimal getCredit() {
        return distributeur.getCredit();
    }

    public Optional<ResumeCommande> getCommande() {
        return distributeur.getCommande().map(c -> new ResumeCommande(c.getBoisson().getNom(),
                c.getOptions(), c.getBoisson().getDescription(), c.getPrixTotal()));
    }

    public String getEtat() {
        return distributeur.getEtat().getNom();
    }

    public boolean estHorsService() {
        return distributeur.estHorsService();
    }

    // ----- Rendu de monnaie -----

    public List<String> getStrategies() {
        return strategies.stream().map(RenduMonnaieStrategy::getNom).toList();
    }

    public String getStrategie() {
        return distributeur.getStrategie().getNom();
    }

    public void choisirStrategie(String nom) {
        distributeur.setStrategie(strategies.stream()
                .filter(s -> s.getNom().equals(nom))
                .findFirst()
                .orElseThrow(() -> new SaisieInvalideException("Stratégie inconnue : " + nom + ".")));
    }

    public Map<Piece, Integer> getPieces() {
        return caisse.getPieces();
    }

    // ----- Administrateur et technicien -----

    public GestionStock getGestionStock() {
        return gestionStock;
    }

    public GestionPrix getGestionPrix() {
        return gestionPrix;
    }

    public GestionVentes getGestionVentes() {
        return gestionVentes;
    }

    public GestionMaintenance getGestionMaintenance() {
        return gestionMaintenance;
    }
}
