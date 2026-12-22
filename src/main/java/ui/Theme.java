package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

/** Couleurs, polices et petits composants communs à tous les écrans. */
public final class Theme {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    static final Color FOND = new Color(0xEEF2F4);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDURE = new Color(0xD5DDE1);
    static final Color TEXTE = new Color(0x1B2B31);
    static final Color TEXTE_DOUX = new Color(0x55676F);
    static final Color PRINCIPAL = new Color(0x0F4C5C);
    static final Color ACCENT = new Color(0xE0A526);
    static final Color SUCCES = new Color(0x1E7145);
    static final Color ERREUR = new Color(0xB3261E);
    static final Color ATTENTION = new Color(0x8A5A00);

    private Theme() {
    }

    public static void installer() {
        UIManager.put("control", FOND);
        UIManager.put("text", TEXTE);
        UIManager.put("nimbusBase", PRINCIPAL);
        UIManager.put("nimbusBlueGrey", new Color(0xC3CED3));
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusSelectionBackground", PRINCIPAL);
        UIManager.put("defaultFont", police(Font.PLAIN, 14));
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            throw new IllegalStateException("L'apparence Nimbus est fournie avec Java", e);
        }
    }

    static Font police(int style, int taille) {
        return new Font(Font.SANS_SERIF, style, taille);
    }

    static JLabel texte(String contenu, int style, int taille, Color couleur) {
        JLabel label = new JLabel(contenu);
        label.setFont(police(style, taille));
        label.setForeground(couleur);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    static JLabel titre(String contenu) {
        return texte(contenu, Font.BOLD, 17, TEXTE);
    }

    /** Panneau transparent dont les composants ont tous la même largeur, sans étirement vertical. */
    static JPanel ligne(int espace, List<? extends JComponent> composants) {
        JPanel panneau = new JPanel(new GridLayout(1, 0, espace, 0)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        panneau.setOpaque(false);
        panneau.setAlignmentX(Component.LEFT_ALIGNMENT);
        composants.forEach(panneau::add);
        return panneau;
    }

    static <T extends JComponent> T marges(T composant, int verticale, int horizontale) {
        composant.setBorder(BorderFactory.createEmptyBorder(verticale, horizontale, verticale, horizontale));
        return composant;
    }
}
