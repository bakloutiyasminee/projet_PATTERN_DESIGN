package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.ArticleMenu;
import model.Montants;

/** Carte d'une boisson ou d'une option : nom, prix, disponibilité et bouton facultatif. */
class CarteArticle extends Carte {

    private final JLabel prix = Theme.texte("", Font.BOLD, 18, Theme.PRINCIPAL);
    private final JLabel disponibilite = Theme.texte("", Font.BOLD, 13, Theme.SUCCES);

    private CarteArticle(ArticleMenu article, boolean avecImage) {
        super(new BorderLayout(12, 10));
        JPanel textes = new JPanel();
        textes.setOpaque(false);
        textes.setLayout(new BoxLayout(textes, BoxLayout.Y_AXIS));
        textes.add(Theme.texte(article.nom(), Font.BOLD, avecImage ? 20 : 16, Theme.TEXTE));
        if (avecImage) {
            textes.add(Theme.texte(article.description(), Font.PLAIN, 13, Theme.TEXTE_DOUX));
            add(new JLabel(new IconeTasse(article.nom())), BorderLayout.WEST);
        }
        textes.add(Box.createVerticalStrut(6));
        textes.add(prix);
        textes.add(disponibilite);
        add(textes, BorderLayout.CENTER);
        mettreAJour(article);
    }

    static CarteArticle boisson(ArticleMenu article) {
        return new CarteArticle(article, true);
    }

    static CarteArticle option(ArticleMenu article) {
        return new CarteArticle(article, false);
    }

    CarteArticle avecBouton(Bouton bouton) {
        add(bouton, BorderLayout.SOUTH);
        return this;
    }

    final void mettreAJour(ArticleMenu article) {
        prix.setText(Montants.formater(article.prix()));
        disponibilite.setText(article.disponible() ? "Disponible" : "Épuisé");
        disponibilite.setForeground(article.disponible() ? Theme.SUCCES : Theme.ERREUR);
    }
}
