package ui;

import facade.DistributeurFacade;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.ArticleMenu;
import model.Montants;

/** Écran principal : présentation du menu et accès aux trois espaces. */
public class EcranAccueil extends Ecran {

    private final Map<String, CarteArticle> cartes = new LinkedHashMap<>();
    private final JLabel credit = Theme.texte("", Font.BOLD, 22, Theme.PRINCIPAL);

    public EcranAccueil(DistributeurFacade facade, Navigation navigation) {
        super(facade, "Bienvenue ! Consultez les boissons librement, puis ouvrez l'espace Client pour commander.");
        JPanel contenu = new JPanel();
        contenu.setOpaque(false);
        contenu.setLayout(new BoxLayout(contenu, BoxLayout.Y_AXIS));
        contenu.add(Theme.titre("Nos boissons"));
        contenu.add(Box.createVerticalStrut(8));
        contenu.add(Theme.ligne(14, creerCartes(facade.afficherBoissons(), true)));
        contenu.add(Box.createVerticalStrut(16));
        contenu.add(Theme.titre("Les options"));
        contenu.add(Box.createVerticalStrut(8));
        contenu.add(Theme.ligne(14, creerCartes(facade.afficherOptions(), false)));
        contenu.add(Box.createVerticalStrut(16));
        contenu.add(Theme.titre("Accéder à un espace"));
        contenu.add(Box.createVerticalStrut(8));
        contenu.add(Theme.ligne(14, List.of(
                Bouton.plein("Espace Client", Theme.PRINCIPAL, navigation::menuClient),
                Bouton.contour("Espace Administrateur", Theme.PRINCIPAL, navigation::menuAdmin),
                Bouton.contour("Espace Technicien", Theme.PRINCIPAL, navigation::menuTechnicien))));
        contenu.add(Box.createVerticalGlue());

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(message, BorderLayout.CENTER);
        entete.add(panneauCredit(), BorderLayout.EAST);

        add(entete, BorderLayout.NORTH);
        add(Defilement.vertical(contenu), BorderLayout.CENTER);
    }

    private List<CarteArticle> creerCartes(List<ArticleMenu> articles, boolean boissons) {
        return articles.stream().map(article -> {
            CarteArticle carte = boissons ? CarteArticle.boisson(article) : CarteArticle.option(article);
            cartes.put(article.nom(), carte);
            return carte;
        }).toList();
    }

    private JPanel panneauCredit() {
        JPanel panneau = Theme.marges(new JPanel(new BorderLayout()), 0, 18);
        panneau.setOpaque(false);
        panneau.add(Theme.texte("Crédit actuel", Font.PLAIN, 13, Theme.TEXTE_DOUX), BorderLayout.NORTH);
        panneau.add(credit, BorderLayout.CENTER);
        return panneau;
    }

    @Override
    public void actualiser() {
        facade.afficherBoissons().forEach(a -> cartes.get(a.nom()).mettreAJour(a));
        facade.afficherOptions().forEach(a -> cartes.get(a.nom()).mettreAJour(a));
        credit.setText(Montants.formater(facade.getCredit()));
    }
}
