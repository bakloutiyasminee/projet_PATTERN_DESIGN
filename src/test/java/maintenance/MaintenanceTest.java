package maintenance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.StockDeTest;
import exception.MachineHorsServiceException;
import exception.OperationImpossibleException;
import exception.SaisieInvalideException;
import facade.DistributeurFacade;
import java.math.BigDecimal;
import model.Cafe;
import model.Caisse;
import model.Ingredients;
import model.Piece;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MaintenanceTest {

    private DistributeurFacade facade;
    private GestionMaintenance maintenance;

    @BeforeEach
    void preparer() {
        StockDeTest.neuf();
        facade = new DistributeurFacade(boisson -> { });
        maintenance = facade.getGestionMaintenance();
    }

    private void vendreUnCafe() {
        facade.insererArgent(new BigDecimal("2"));
        facade.choisirBoisson(Cafe.NOM);
        facade.confirmerCommande();
    }

    @Test
    void uneMachineNeuveNADAucuneAlerte() {
        assertEquals("En attente", maintenance.consulterEtat());
        assertEquals(4, maintenance.consulterControles().size());
        assertTrue(maintenance.consulterAlertes().isEmpty());
    }

    @Test
    void miseHorsServicePuisRemiseEnService() {
        maintenance.mettreHorsService();
        assertTrue(facade.estHorsService());
        assertThrows(MachineHorsServiceException.class, () -> facade.insererArgent(BigDecimal.ONE));

        maintenance.remettreEnService();
        assertFalse(facade.estHorsService());
        vendreUnCafe();
        assertEquals(2, maintenance.consulterJournal().size());
    }

    @Test
    void rembourseLeClientLorsDeLArret() {
        facade.insererArgent(new BigDecimal("3"));
        assertEquals(new BigDecimal("3.00"), maintenance.mettreHorsService().total());
    }

    @Test
    void lesInterventionsExigentLArretDeLaMachine() {
        assertThrows(OperationImpossibleException.class, maintenance::nettoyer);
        assertThrows(OperationImpossibleException.class, maintenance::rechargerMonnaie);
        assertThrows(OperationImpossibleException.class, maintenance::reparerPannes);
        assertThrows(OperationImpossibleException.class, maintenance::remettreEnService);
        assertTrue(maintenance.consulterJournal().isEmpty());
    }

    @Test
    void unePanneBloqueLaRemiseEnServiceJusquASaReparation() {
        maintenance.declarerPanne("Fuite d'eau");
        assertEquals("Hors service", maintenance.consulterEtat());
        assertEquals(new Controle("Mécanisme", Niveau.BLOQUANT, "Fuite d'eau"),
                maintenance.consulterAlertes().get(0));
        maintenance.declarerPanne("Écran éteint");
        assertEquals(2, maintenance.consulterAlertes().size());
        assertThrows(OperationImpossibleException.class, maintenance::remettreEnService);
        assertTrue(facade.estHorsService());

        maintenance.reparerPannes();
        maintenance.remettreEnService();
        assertEquals("En attente", maintenance.consulterEtat());
    }

    @Test
    void refuseUnePanneSansDescription() {
        assertThrows(SaisieInvalideException.class, () -> maintenance.declarerPanne("  "));
        assertFalse(facade.estHorsService());
    }

    @Test
    void leNettoyageRemetLeCompteurAZero() {
        facade.getGestionStock().ajouter(Cafe.NOM, 20);
        for (int i = 0; i < CompteurEntretien.SEUIL_NETTOYAGE; i++) {
            facade.insererArgent(new BigDecimal("1.50"));
            facade.choisirBoisson(Cafe.NOM);
            facade.confirmerCommande();
        }
        assertEquals("Entretien", maintenance.consulterAlertes().get(0).element());
        maintenance.mettreHorsService();
        maintenance.nettoyer();
        assertTrue(maintenance.consulterAlertes().isEmpty());
    }

    @Test
    void laRechargeCompleteLaReserveDeMonnaie() {
        for (int i = 0; i < 17; i++) {
            vendreUnCafe();
        }
        assertEquals(3, facade.getPieces().get(Piece.CINQ_CENTS_MILLIMES));
        assertTrue(maintenance.consulterAlertes().stream().anyMatch(c -> c.element().equals("Monnaie")));
        maintenance.mettreHorsService();
        maintenance.rechargerMonnaie();
        assertEquals(Caisse.NIVEAU_INITIAL, facade.getPieces().get(Piece.CINQ_CENTS_MILLIMES));
        assertEquals(37, facade.getPieces().get(Piece.DEUX_DINARS));
    }

    @Test
    void leDiagnosticSignaleLeStockFaibleEtEstJournalise() {
        StockDeTest.laisser(Ingredients.SUCRE, 2);
        assertEquals("Stock faible : Sucre (2)", maintenance.diagnostiquer().get(0).detail());
        assertEquals("Diagnostic : 1 alerte(s)", maintenance.consulterJournal().get(0).description());
    }
}
