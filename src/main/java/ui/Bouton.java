package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/** Bouton arrondi, plein ou à contour. */
class Bouton extends JButton {

    private static final int RAYON = 12;

    private final Color couleur;
    private boolean plein;

    private Bouton(String texte, Color couleur, boolean plein, Runnable action) {
        super(texte);
        this.couleur = couleur;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.police(Font.BOLD, 14));
        Theme.marges(this, 9, 14);
        setPlein(plein);
        addActionListener(e -> action.run());
    }

    static Bouton plein(String texte, Color couleur, Runnable action) {
        return new Bouton(texte, couleur, true, action);
    }

    static Bouton contour(String texte, Color couleur, Runnable action) {
        return new Bouton(texte, couleur, false, action);
    }

    final void setPlein(boolean plein) {
        this.plein = plein;
        setForeground(plein ? Color.WHITE : couleur);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fond());
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, RAYON, RAYON);
        g2.setColor(isFocusOwner() ? Theme.ACCENT : couleur);
        g2.setStroke(new BasicStroke(isFocusOwner() ? 2f : 1f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, RAYON, RAYON);
        g2.dispose();
        super.paintComponent(g);
    }

    private Color fond() {
        if (plein) {
            return getModel().isRollover() ? couleur.darker() : couleur;
        }
        return getModel().isRollover() ? Theme.FOND : Theme.SURFACE;
    }
}
