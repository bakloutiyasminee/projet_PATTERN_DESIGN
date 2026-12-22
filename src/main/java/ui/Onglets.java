package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Onglets composés de boutons au style de l'application. */
class Onglets extends JPanel {

    private final CardLayout pages = new CardLayout();
    private final JPanel contenu = new JPanel(pages);
    private final JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final Map<String, Bouton> boutons = new LinkedHashMap<>();

    Onglets() {
        super(new BorderLayout(0, 12));
        setOpaque(false);
        barre.setOpaque(false);
        contenu.setOpaque(false);
        add(barre, BorderLayout.NORTH);
        add(contenu, BorderLayout.CENTER);
    }

    void ajouter(String titre, JComponent page) {
        Bouton bouton = Bouton.contour(titre, Theme.PRINCIPAL, () -> selectionner(titre));
        bouton.setName("onglet " + titre);
        boutons.put(titre, bouton);
        barre.add(bouton);
        contenu.add(page, titre);
        bouton.setPlein(boutons.size() == 1);
    }

    private void selectionner(String titre) {
        pages.show(contenu, titre);
        boutons.forEach((nom, bouton) -> bouton.setPlein(nom.equals(titre)));
    }
}
