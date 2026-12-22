package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.StockDeTest;
import facade.DistributeurFacade;
import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Utilise les vrais écrans, sans ouvrir de fenêtre : boutons, saisies, messages et tableaux. */
class EcransTest {

    private DistributeurFacade facade;
    private final AtomicBoolean distributionFinie = new AtomicBoolean();

    @BeforeEach
    void preparer() {
        StockDeTest.neuf();
        facade = new DistributeurFacade(boisson -> { });
    }

    private final class NavigationDeTest implements Navigation {
        @Override
        public void menuAccueil() { }

        @Override
        public void menuClient() { }

        @Override
        public void menuAdmin() { }

        @Override
        public void menuTechnicien() { }

        @Override
        public void actualiser() {
            distributionFinie.set(true);
        }
    }

    private static <T> T trouver(Container parent, String nom, Class<T> type) {
        T resultat = chercher(parent, nom, type);
        if (resultat == null) {
            throw new AssertionError("Composant introuvable : " + nom);
        }
        return resultat;
    }

    private static <T> T chercher(Container parent, String nom, Class<T> type) {
        for (Component composant : parent.getComponents()) {
            if (nom.equals(composant.getName()) && type.isInstance(composant)) {
                return type.cast(composant);
            }
            if (composant instanceof Container conteneur) {
                T resultat = chercher(conteneur, nom, type);
                if (resultat != null) {
                    return resultat;
                }
            }
        }
        return null;
    }

    private static void cliquer(Container ecran, String nom) throws Exception {
        SwingUtilities.invokeAndWait(() -> trouver(ecran, nom, JButton.class).doClick(0));
    }

    private static void saisir(Container ecran, String nom, String texte) throws Exception {
        SwingUtilities.invokeAndWait(() -> trouver(ecran, nom, JTextComponent.class).setText(texte));
    }

    private static void verifierMessage(Container ecran, String attendu) {
        String message = trouver(ecran, "message", JTextComponent.class).getText();
        assertTrue(message.contains(attendu), message);
    }

    @Test
    void lEcranClientRealiseUnAchatComplet() throws Exception {
        EcranClient ecran = new EcranClient(facade, new NavigationDeTest());
        cliquer(ecran, "choisir Café");
        verifierMessage(ecran, "aucun argent n'a été inséré");
        saisir(ecran, "montant", "abc");
        cliquer(ecran, "inserer");
        verifierMessage(ecran, "Montant invalide");
        saisir(ecran, "montant", "3");
        cliquer(ecran, "inserer");
        cliquer(ecran, "choisir Café");
        cliquer(ecran, "ajouter Sucre");
        cliquer(ecran, "ajouter Double dose");
        assertEquals(new BigDecimal("2.20"), facade.getCommande().orElseThrow().prixTotal());

        cliquer(ecran, "confirmer");
        Instant limite = Instant.now().plus(Duration.ofSeconds(5));
        while (!distributionFinie.get() && Instant.now().isBefore(limite)) {
            Thread.sleep(10);
        }
        verifierMessage(ecran, "Monnaie rendue : 0,80 DT");
        assertEquals(1, facade.getGestionVentes().consulterHistorique().size());
    }

    @Test
    void lEcranClientAnnuleEtRembourse() throws Exception {
        EcranClient ecran = new EcranClient(facade, new NavigationDeTest());
        cliquer(ecran, "piece 5");
        cliquer(ecran, "choisir Thé");
        cliquer(ecran, "annuler");
        verifierMessage(ecran, "Remboursement : 5,00 DT");
        assertEquals("En attente", facade.getEtat());
    }

    @Test
    void lEcranAdminModifieStockEtPrix() throws Exception {
        EcranAdmin ecran = new EcranAdmin(facade);
        SwingUtilities.invokeAndWait(() -> trouver(ecran, "stock article", JComboBox.class).setSelectedItem("Lait"));
        saisir(ecran, "stock valeur", "12");
        cliquer(ecran, "stock valider");
        assertEquals(42, StockDeTest.quantite("Lait"));
        assertEquals(42, trouver(ecran, "table stocks", JTable.class).getValueAt(4, 1));

        saisir(ecran, "prix valeur", "1,75");
        cliquer(ecran, "prix valider");
        assertEquals("1,75 DT", trouver(ecran, "table prix", JTable.class).getValueAt(0, 1));
        assertEquals(new BigDecimal("1.75"), facade.afficherBoissons().get(0).prix());
        saisir(ecran, "stock valeur", "1,5");
        cliquer(ecran, "stock valider");
        verifierMessage(ecran, "Quantité invalide");
    }

    @Test
    void lEcranTechnicienGereUnePanne() throws Exception {
        EcranTechnicien ecran = new EcranTechnicien(facade);
        saisir(ecran, "panne", "Fuite");
        cliquer(ecran, "Déclarer la panne");
        assertTrue(facade.estHorsService());
        cliquer(ecran, "Remettre en service");
        verifierMessage(ecran, "réparez les pannes");
        cliquer(ecran, "Réparer les pannes");
        cliquer(ecran, "Remettre en service");
        assertEquals("En attente", facade.getEtat());
        assertEquals(3, trouver(ecran, "table journal", JTable.class).getRowCount());
    }
}
