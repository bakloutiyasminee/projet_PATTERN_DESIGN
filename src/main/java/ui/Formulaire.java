package ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Collection;
import java.util.function.BiConsumer;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Petit formulaire « article + valeur + bouton » utilisé pour les stocks et les prix. */
class Formulaire extends Carte {

    private final JComboBox<String> article;
    private final JTextField valeur = new JTextField(8);

    Formulaire(String nom, Collection<String> articles, String libelle, String action,
               BiConsumer<String, String> envoi) {
        super(new FlowLayout(FlowLayout.LEFT, 10, 0));
        article = new JComboBox<>(articles.toArray(String[]::new));
        article.setName(nom + " article");
        article.setPreferredSize(new Dimension(150, 34));
        valeur.setName(nom + " valeur");
        valeur.setPreferredSize(new Dimension(110, 34));
        Runnable envoyer = () -> envoi.accept((String) article.getSelectedItem(), valeur.getText());
        valeur.addActionListener(e -> envoyer.run());
        Bouton bouton = Bouton.plein(action, Theme.PRINCIPAL, envoyer);
        bouton.setName(nom + " valider");
        add(Theme.texte("Article", Font.PLAIN, 14, Theme.TEXTE));
        add(article);
        add(Theme.texte(libelle, Font.PLAIN, 14, Theme.TEXTE));
        add(valeur);
        add(bouton);
    }

    void vider() {
        valeur.setText("");
    }
}
