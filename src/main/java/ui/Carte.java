package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Panneau blanc aux coins arrondis, mis en évidence lorsqu'il est sélectionné. */
class Carte extends JPanel {

    private static final int RAYON = 18;

    private boolean selectionnee;
    private int largeurFixe;

    Carte(LayoutManager disposition) {
        super(disposition);
        setOpaque(false);
        Theme.marges(this, 16, 18);
    }

    /** Chiffre clé accompagné de son titre. */
    static Carte indicateur(String titre, JLabel valeur) {
        Carte carte = new Carte(new BorderLayout(0, 4));
        carte.add(Theme.texte(titre, Font.PLAIN, 13, Theme.TEXTE_DOUX), BorderLayout.NORTH);
        carte.add(valeur, BorderLayout.CENTER);
        return carte;
    }

    /** Impose la largeur ; la hauteur continue de suivre le contenu. */
    Carte avecLargeur(int largeur) {
        largeurFixe = largeur;
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension taille = super.getPreferredSize();
        return largeurFixe > 0 ? new Dimension(largeurFixe, taille.height) : taille;
    }

    void setSelectionnee(boolean selectionnee) {
        this.selectionnee = selectionnee;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, RAYON, RAYON);
        g2.setColor(selectionnee ? Theme.ACCENT : Theme.BORDURE);
        g2.setStroke(new BasicStroke(selectionnee ? 3f : 1f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, RAYON, RAYON);
        g2.dispose();
        super.paintComponent(g);
    }
}
