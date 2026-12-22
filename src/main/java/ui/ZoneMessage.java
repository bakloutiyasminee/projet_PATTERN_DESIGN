package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.plaf.basic.BasicTextAreaUI;

/** Bandeau affichant le dernier message : information, confirmation ou erreur. */
class ZoneMessage extends JPanel {

    private final JTextArea texte = new JTextArea(2, 20);

    ZoneMessage(String accueil) {
        super(new BorderLayout());
        setBackground(Theme.SURFACE);
        texte.setName("message");
        texte.setUI(new BasicTextAreaUI());
        texte.setEditable(false);
        texte.setFocusable(false);
        texte.setLineWrap(true);
        texte.setWrapStyleWord(true);
        texte.setOpaque(false);
        texte.setFont(Theme.police(Font.BOLD, 15));
        texte.setBorder(null);
        add(texte, BorderLayout.CENTER);
        information(accueil);
    }

    final void information(String message) {
        afficher(message, Theme.PRINCIPAL);
    }

    void succes(String message) {
        afficher(message, Theme.SUCCES);
    }

    void erreur(String message) {
        afficher(message, Theme.ERREUR);
    }

    private void afficher(String message, Color couleur) {
        texte.setText(message);
        texte.setForeground(couleur);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, couleur),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
    }
}
