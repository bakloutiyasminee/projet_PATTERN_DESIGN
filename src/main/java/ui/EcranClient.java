package ui;

import exception.DistributeurException;
import facade.DistributeurFacade;
import facade.ResumeCommande;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.stream.Stream;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import model.ArticleMenu;
import model.Monnaie;
import model.Montants;
import model.Recu;

/** Espace client : paiement, choix, personnalisation, confirmation et annulation. */
public class EcranClient extends Ecran {

    private static final int LARGEUR_PAIEMENT = 330;

    private final transient Navigation navigation;
    private final Map<String, CarteArticle> boissons = new LinkedHashMap<>();
    private final Map<String, CarteArticle> options = new LinkedHashMap<>();
    private final JLabel credit = Theme.texte("", Font.BOLD, 30, Theme.PRINCIPAL);
    private final JTextField montant = new JTextField();
    private final JLabel detail = Theme.texte("", Font.PLAIN, 14, Theme.TEXTE);
    private final JLabel total = Theme.texte("", Font.BOLD, 24, Theme.TEXTE);

    public EcranClient(DistributeurFacade facade, Navigation navigation) {
        super(facade, "Insérez de l'argent, puis choisissez votre boisson.");
        this.navigation = navigation;
        add(message, BorderLayout.NORTH);
        add(Defilement.vertical(panneauMenu()), BorderLayout.CENTER);
        add(Defilement.vertical(panneauCommande()), BorderLayout.EAST);
        actualiser();
    }

    // ----- Construction -----

    private JPanel panneauMenu() {
        for (ArticleMenu a : facade.afficherBoissons()) {
            boissons.put(a.nom(), CarteArticle.boisson(a).avecBouton(
                    nommer(Bouton.plein("Choisir", Theme.PRINCIPAL, () -> choisir(a.nom())), "choisir " + a.nom())));
        }
        for (ArticleMenu a : facade.afficherOptions()) {
            options.put(a.nom(), CarteArticle.option(a).avecBouton(
                    nommer(Bouton.contour("Ajouter", Theme.PRINCIPAL, () -> ajouter(a.nom())), "ajouter " + a.nom())));
        }
        JPanel panneau = colonne();
        panneau.add(Theme.titre("1. Choisissez une boisson"));
        panneau.add(Box.createVerticalStrut(8));
        panneau.add(Theme.ligne(12, List.copyOf(boissons.values())));
        panneau.add(Box.createVerticalStrut(18));
        panneau.add(Theme.titre("2. Personnalisez-la"));
        panneau.add(Box.createVerticalStrut(8));
        panneau.add(Theme.ligne(12, List.copyOf(options.values())));
        panneau.add(Box.createVerticalStrut(10));
        panneau.add(nommer(Bouton.contour("Retirer les options", Theme.TEXTE_DOUX, this::retirerOptions),
                "retirer options"));
        panneau.add(Box.createVerticalGlue());
        return panneau;
    }

    private JPanel panneauCommande() {
        Carte carte = new Carte(new BorderLayout());
        JPanel panneau = colonne();
        panneau.add(Theme.texte("Crédit disponible", Font.PLAIN, 13, Theme.TEXTE_DOUX));
        panneau.add(credit);
        panneau.add(Box.createVerticalStrut(8));
        panneau.add(Theme.ligne(6, Stream.of("0.50", "1", "2", "5").map(this::boutonPiece).toList()));
        panneau.add(Box.createVerticalStrut(8));
        panneau.add(ligneMontantLibre());
        panneau.add(Box.createVerticalStrut(22));
        panneau.add(Theme.titre("Votre commande"));
        panneau.add(Box.createVerticalStrut(4));
        panneau.add(detail);
        panneau.add(Box.createVerticalStrut(10));
        panneau.add(Theme.texte("Prix total", Font.PLAIN, 13, Theme.TEXTE_DOUX));
        panneau.add(total);
        panneau.add(Box.createVerticalStrut(14));
        panneau.add(largeur(nommer(Bouton.plein("Confirmer la commande", Theme.SUCCES, this::confirmer), "confirmer")));
        panneau.add(Box.createVerticalStrut(8));
        panneau.add(largeur(nommer(Bouton.contour("Annuler et récupérer mon argent", Theme.ERREUR, this::annuler),
                "annuler")));
        carte.add(panneau, BorderLayout.NORTH);
        return carte.avecLargeur(LARGEUR_PAIEMENT);
    }

    private Bouton boutonPiece(String valeur) {
        BigDecimal piece = new BigDecimal(valeur);
        String libelle = valeur.replace('.', ',');
        Bouton bouton = nommer(Bouton.contour(libelle, Theme.PRINCIPAL, () -> executer(() -> inserer(piece))),
                "piece " + valeur);
        bouton.setToolTipText("Insérer " + Montants.formater(piece));
        return Theme.marges(bouton, 9, 4);
    }

    private JPanel ligneMontantLibre() {
        Runnable insertion = () -> executer(() -> {
            inserer(Saisie.montant(montant.getText()));
            montant.setText("");
        });
        montant.setName("montant");
        montant.setToolTipText("Autre montant en dinars, par exemple 3 ou 1,50");
        montant.addActionListener(e -> insertion.run());
        JPanel ligne = new JPanel(new BorderLayout(8, 4));
        ligne.setOpaque(false);
        ligne.setAlignmentX(Component.LEFT_ALIGNMENT);
        ligne.add(Theme.texte("Autre montant (DT)", Font.PLAIN, 13, Theme.TEXTE_DOUX), BorderLayout.NORTH);
        ligne.add(montant, BorderLayout.CENTER);
        ligne.add(nommer(Bouton.plein("Insérer", Theme.PRINCIPAL, insertion), "inserer"), BorderLayout.EAST);
        return ligne;
    }

    private static JPanel colonne() {
        JPanel panneau = new JPanel();
        panneau.setOpaque(false);
        panneau.setLayout(new BoxLayout(panneau, BoxLayout.Y_AXIS));
        return panneau;
    }

    private static Bouton nommer(Bouton bouton, String nom) {
        bouton.setName(nom);
        return bouton;
    }

    private static Bouton largeur(Bouton bouton) {
        bouton.setAlignmentX(Component.LEFT_ALIGNMENT);
        bouton.setMaximumSize(new Dimension(Integer.MAX_VALUE, bouton.getPreferredSize().height));
        return bouton;
    }

    // ----- Actions -----

    private void inserer(BigDecimal valeur) {
        facade.insererArgent(valeur);
        message.succes(Montants.formater(valeur) + " insérés. Choisissez votre boisson.");
    }

    private void choisir(String nom) {
        executer(() -> {
            facade.choisirBoisson(nom);
            message.succes(nom + " sélectionné. Ajoutez des options ou confirmez.");
        });
    }

    private void ajouter(String option) {
        executer(() -> {
            facade.ajouterOption(option);
            message.succes("Option ajoutée : " + option + ".");
        });
    }

    private void retirerOptions() {
        Optional<ResumeCommande> commande = facade.getCommande();
        if (commande.isPresent()) {
            choisir(commande.get().boisson());
        } else {
            message.information("Aucune option à retirer.");
        }
    }

    private void annuler() {
        executer(() -> {
            Monnaie remboursement = facade.annulerCommande();
            message.succes("Commande annulée. Remboursement : " + decrire(remboursement));
        });
    }

    /** La préparation dure quelques secondes : elle s'exécute hors du thread graphique. */
    private void confirmer() {
        message.information("Préparation de votre boisson en cours…");
        new SwingWorker<Recu, Void>() {
            @Override
            protected Recu doInBackground() {
                return facade.confirmerCommande();
            }

            @Override
            protected void done() {
                afficherResultat(this);
                navigation.actualiser();
            }
        }.execute();
    }

    private void afficherResultat(SwingWorker<Recu, Void> tache) {
        try {
            Recu recu = tache.get();
            message.succes("Votre boisson est prête : " + recu.vente().description()
                    + ". Monnaie rendue : " + decrire(recu.monnaie()));
        } catch (ExecutionException e) {
            if (!(e.getCause() instanceof DistributeurException)) {
                throw new IllegalStateException(e.getCause());
            }
            message.erreur(e.getCause().getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String decrire(Monnaie monnaie) {
        String montantRendu = Montants.formater(monnaie.total());
        return monnaie.pieces().isEmpty() ? montantRendu + "." : montantRendu + " (" + monnaie.detail() + ").";
    }

    // ----- Affichage -----

    @Override
    public final void actualiser() {
        Optional<ResumeCommande> commande = facade.getCommande();
        String choix = commande.map(ResumeCommande::boisson).orElse("");
        List<String> ajoutees = commande.map(ResumeCommande::options).orElse(List.of());
        for (ArticleMenu a : facade.afficherBoissons()) {
            boissons.get(a.nom()).mettreAJour(a);
            boissons.get(a.nom()).setSelectionnee(a.nom().equals(choix));
        }
        for (ArticleMenu a : facade.afficherOptions()) {
            options.get(a.nom()).mettreAJour(a);
            options.get(a.nom()).setSelectionnee(ajoutees.contains(a.nom()));
        }
        credit.setText(Montants.formater(facade.getCredit()));
        detail.setText(commande.map(ResumeCommande::description).orElse("Aucune boisson choisie"));
        detail.setToolTipText(detail.getText());
        total.setText(Montants.formater(commande.map(ResumeCommande::prixTotal).orElse(Montants.ZERO)));
    }
}
