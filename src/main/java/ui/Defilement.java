package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

/** Contenu qui occupe toute la largeur et défile verticalement si la fenêtre est trop basse. */
final class Defilement extends JPanel implements Scrollable {

    private static final int PAS = 24;

    private Defilement(JComponent contenu) {
        super(new BorderLayout());
        setOpaque(false);
        add(contenu, BorderLayout.CENTER);
    }

    static JScrollPane vertical(JComponent contenu) {
        JScrollPane defilement = new JScrollPane(new Defilement(contenu),
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.setViewportBorder(BorderFactory.createEmptyBorder());
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        return defilement;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return PAS;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return visible.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    /** Occupe toute la hauteur lorsqu'il y a de la place. */
    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent().getHeight() > getPreferredSize().height;
    }
}
