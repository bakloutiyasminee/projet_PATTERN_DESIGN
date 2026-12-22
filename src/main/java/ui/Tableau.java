package ui;

import java.awt.Component;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Tableau en lecture seule avec défilement. */
class Tableau extends JScrollPane {

    private final DefaultTableModel modele;
    private final JTable table;

    Tableau(String nom, String... colonnes) {
        modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
        table = new JTable(modele);
        table.setName(nom);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.BORDURE);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new EnTete());
        table.setFont(Theme.police(Font.PLAIN, 14));
        table.setDefaultRenderer(Object.class, new Cellule());
        setViewportView(table);
        setViewportBorder(BorderFactory.createEmptyBorder());
        getViewport().setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createLineBorder(Theme.BORDURE));
    }

    /** Largeurs relatives des colonnes. */
    Tableau avecLargeurs(int... largeurs) {
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        return this;
    }

    void remplir(List<Object[]> lignes) {
        modele.setRowCount(0);
        lignes.forEach(modele::addRow);
    }

    private static final class EnTete extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
                                                       boolean focus, int ligne, int colonne) {
            JLabel cellule = (JLabel) super.getTableCellRendererComponent(
                    table, valeur, false, false, ligne, colonne);
            cellule.setFont(Theme.police(Font.BOLD, 14));
            cellule.setForeground(Theme.PRINCIPAL);
            cellule.setBackground(Theme.BORDURE);
            return Theme.marges(cellule, 7, 10);
        }
    }

    private static final class Cellule extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
                                                       boolean focus, int ligne, int colonne) {
            JLabel cellule = (JLabel) super.getTableCellRendererComponent(
                    table, valeur, selection, false, ligne, colonne);
            cellule.setToolTipText(String.valueOf(valeur));
            if (!selection) {
                cellule.setBackground(Theme.SURFACE);
            }
            return Theme.marges(cellule, 0, 10);
        }
    }
}
