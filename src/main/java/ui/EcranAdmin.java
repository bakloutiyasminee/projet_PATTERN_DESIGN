package ui;

import admin.ArticleStock;
import facade.DistributeurFacade;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Montants;

/** Espace administrateur : stocks, prix, ventes, alertes et rendu de monnaie. */
public class EcranAdmin extends Ecran {

    private final Tableau stocks = new Tableau("table stocks", "Article", "Quantité", "Niveau");
    private final Tableau prix = new Tableau("table prix", "Article", "Prix");
    private final Tableau ventes = new Tableau("table ventes", "Date", "Boisson", "Prix payé")
            .avecLargeurs(180, 340, 100);
    private final Tableau classement = new Tableau("table classement", "Boisson", "Ventes");
    private final Tableau alertes = new Tableau("table alertes", "Article", "Quantité restante", "Niveau");
    private final Tableau pieces = new Tableau("table pieces", "Pièce", "Nombre en réserve");
    private final JLabel chiffreAffaires = Theme.texte("", Font.BOLD, 26, Theme.PRINCIPAL);
    private final JLabel nombreVentes = Theme.texte("", Font.BOLD, 26, Theme.PRINCIPAL);
    private final JLabel meilleureVente = Theme.texte("", Font.BOLD, 26, Theme.PRINCIPAL);
    private final Formulaire formulaireStock;
    private final Formulaire formulairePrix;

    public EcranAdmin(DistributeurFacade facade) {
        super(facade, "Gérez les stocks et les prix, et suivez les ventes.");
        formulaireStock = new Formulaire("stock",
                facade.getGestionStock().consulterStock().stream().map(ArticleStock::nom).toList(),
                "Quantité à ajouter", "Ajouter au stock", this::ajouterStock);
        formulairePrix = new Formulaire("prix", facade.getGestionPrix().consulterPrix().keySet(),
                "Nouveau prix (DT)", "Modifier le prix", this::modifierPrix);

        Onglets onglets = new Onglets();
        onglets.ajouter("Stocks", page(stocks, formulaireStock));
        onglets.ajouter("Prix", page(prix, formulairePrix));
        onglets.ajouter("Ventes", pageVentes());
        onglets.ajouter("Alertes", alertes);
        onglets.ajouter("Monnaie", page(pieces, panneauStrategie()));
        add(message, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
        actualiser();
    }

    // ----- Construction -----

    private static JPanel page(JComponent tableau, JComponent formulaire) {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.add(tableau, BorderLayout.CENTER);
        page.add(formulaire, BorderLayout.SOUTH);
        return page;
    }

    private JPanel pageVentes() {
        JPanel page = new JPanel(new BorderLayout(12, 12));
        page.setOpaque(false);
        page.add(Theme.ligne(12, List.of(
                Carte.indicateur("Chiffre d'affaires", chiffreAffaires),
                Carte.indicateur("Nombre de ventes", nombreVentes),
                Carte.indicateur("Boisson la plus vendue", meilleureVente))), BorderLayout.NORTH);
        page.add(ventes, BorderLayout.CENTER);
        classement.setPreferredSize(new Dimension(260, 0));
        page.add(classement, BorderLayout.EAST);
        return page;
    }

    private JPanel panneauStrategie() {
        JComboBox<String> choix = new JComboBox<>(facade.getStrategies().toArray(String[]::new));
        choix.setName("strategie");
        choix.setPreferredSize(new Dimension(290, 34));
        choix.setSelectedItem(facade.getStrategie());
        Bouton appliquer = Bouton.plein("Appliquer", Theme.PRINCIPAL, () -> executer(() -> {
            facade.choisirStrategie((String) choix.getSelectedItem());
            message.succes("Rendu de monnaie : " + facade.getStrategie() + ".");
        }));
        appliquer.setName("appliquer strategie");
        Carte panneau = new Carte(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panneau.add(Theme.texte("Rendu de monnaie", Font.PLAIN, 14, Theme.TEXTE));
        panneau.add(choix);
        panneau.add(appliquer);
        return panneau;
    }

    // ----- Actions -----

    private void ajouterStock(String article, String quantite) {
        executer(() -> {
            int nombre = Saisie.quantite(quantite);
            facade.getGestionStock().ajouter(article, nombre);
            formulaireStock.vider();
            message.succes("Stock mis à jour : +" + nombre + " " + article + ".");
        });
    }

    private void modifierPrix(String article, String nouveauPrix) {
        executer(() -> {
            facade.getGestionPrix().modifierPrix(article, Saisie.montant(nouveauPrix));
            formulairePrix.vider();
            message.succes("Prix modifié : " + article + " à "
                    + Montants.formater(facade.getGestionPrix().consulterPrix().get(article)) + ".");
        });
    }

    // ----- Affichage -----

    @Override
    public final void actualiser() {
        stocks.remplir(lignesDeStock(facade.getGestionStock().consulterStock()));
        alertes.remplir(lignesDeStock(facade.getGestionStock().consulterAlertes()));
        prix.remplir(facade.getGestionPrix().consulterPrix().entrySet().stream()
                .map(e -> new Object[] {e.getKey(), Montants.formater(e.getValue())}).toList());
        pieces.remplir(facade.getPieces().entrySet().stream()
                .map(e -> new Object[] {Montants.formater(e.getKey().getValeur()), e.getValue()}).toList());
        actualiserVentes();
    }

    private void actualiserVentes() {
        ventes.remplir(facade.getGestionVentes().consulterHistorique().stream()
                .map(v -> new Object[] {v.date().format(Theme.DATE), v.description(), Montants.formater(v.montant())})
                .toList());
        Map<String, Long> totaux = facade.getGestionVentes().consulterBoissonsLesPlusVendues();
        classement.remplir(totaux.entrySet().stream()
                .map(e -> new Object[] {e.getKey(), e.getValue()}).toList());
        chiffreAffaires.setText(Montants.formater(facade.getGestionVentes().consulterChiffreAffaires()));
        nombreVentes.setText(String.valueOf(facade.getGestionVentes().consulterHistorique().size()));
        meilleureVente.setText(totaux.keySet().stream().findFirst().orElse("Aucune"));
    }

    private static List<Object[]> lignesDeStock(List<ArticleStock> articles) {
        return articles.stream().map(a -> new Object[] {a.nom(), a.quantite(), a.niveau()}).toList();
    }
}
