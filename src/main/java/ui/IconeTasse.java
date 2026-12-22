package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Map;
import javax.swing.Icon;
import model.Cafe;
import model.Chocolat;
import model.The;

/** Tasse fumante dessinée, remplie de la couleur de la boisson. */
class IconeTasse implements Icon {

    private static final int LARGEUR = 64;
    private static final int HAUTEUR = 72;
    private static final Map<String, Color> COULEURS = Map.of(
            Cafe.NOM, new Color(0x4A2C1A),
            The.NOM, new Color(0x7D9B3C),
            Chocolat.NOM, new Color(0x7B3F2A));

    private final Color boisson;

    IconeTasse(String nom) {
        boisson = COULEURS.getOrDefault(nom, Theme.PRINCIPAL);
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.BORDURE);
        dessinerVapeur(g2, 24);
        dessinerVapeur(g2, 38);
        g2.setColor(boisson);
        g2.drawOval(47, 34, 15, 17);
        g2.fill(corpsDeLaTasse());
        g2.fillRoundRect(6, 66, 52, 4, 4, 4);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.fillRoundRect(17, 34, 5, 20, 5, 5);
        g2.dispose();
    }

    private void dessinerVapeur(Graphics2D g2, int x) {
        Path2D vapeur = new Path2D.Double();
        vapeur.moveTo(x, 22);
        vapeur.curveTo(x - 6, 16, x + 6, 11, x, 4);
        g2.draw(vapeur);
    }

    private Path2D corpsDeLaTasse() {
        Path2D corps = new Path2D.Double();
        corps.moveTo(10, 28);
        corps.lineTo(54, 28);
        corps.curveTo(54, 50, 48, 62, 40, 62);
        corps.lineTo(24, 62);
        corps.curveTo(16, 62, 10, 50, 10, 28);
        corps.closePath();
        return corps;
    }

    @Override
    public int getIconWidth() {
        return LARGEUR;
    }

    @Override
    public int getIconHeight() {
        return HAUTEUR;
    }
}
