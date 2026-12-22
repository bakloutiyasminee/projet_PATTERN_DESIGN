package admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.StockDeTest;
import exception.SaisieInvalideException;
import facade.DistributeurFacade;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import model.Cafe;
import model.Options;
import model.The;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdministrationTest {

    private DistributeurFacade facade;

    @BeforeEach
    void preparer() {
        StockDeTest.neuf();
        facade = new DistributeurFacade(boisson -> { });
    }

    private void vendre(String boisson) {
        facade.insererArgent(new BigDecimal("5"));
        facade.choisirBoisson(boisson);
        facade.confirmerCommande();
    }

    @Test
    void consulteEtCompleteLeStockPartage() {
        GestionStock gestion = facade.getGestionStock();
        assertEquals(7, gestion.consulterStock().size());
        gestion.ajouter(Cafe.NOM, 15);
        assertEquals(new ArticleStock(Cafe.NOM, 35, NiveauStock.NORMAL), gestion.consulterStock().get(0));
        assertEquals(35, StockDeTest.quantite(Cafe.NOM));
    }

    @Test
    void refuseUnAjoutInvalide() {
        GestionStock gestion = facade.getGestionStock();
        assertThrows(SaisieInvalideException.class, () -> gestion.ajouter("Cola", 5));
        assertThrows(SaisieInvalideException.class, () -> gestion.ajouter(Cafe.NOM, -5));
        assertEquals(7, gestion.consulterStock().size());
    }

    @Test
    void lAjoutRendLaBoissonDeNouveauDisponible() {
        StockDeTest.laisser(The.NOM, 0);
        assertEquals(List.of(new ArticleStock(The.NOM, 0, NiveauStock.EPUISE)),
                facade.getGestionStock().consulterAlertes());
        facade.getGestionStock().ajouter(The.NOM, 10);
        assertTrue(facade.getGestionStock().consulterAlertes().isEmpty());
        vendre(The.NOM);
        assertEquals(9, StockDeTest.quantite(The.NOM));
    }

    @Test
    void lesNouveauxPrixSAppliquentChezLeClient() {
        facade.getGestionPrix().modifierPrix(Cafe.NOM, new BigDecimal("1.75"));
        facade.getGestionPrix().modifierPrix(Options.SUCRE, new BigDecimal("0.25"));
        assertEquals(new BigDecimal("1.75"), facade.afficherBoissons().get(0).prix());

        facade.insererArgent(new BigDecimal("3"));
        facade.choisirBoisson(Cafe.NOM);
        facade.ajouterOption(Options.SUCRE);
        assertEquals(new BigDecimal("2.00"), facade.getCommande().orElseThrow().prixTotal());
    }

    @Test
    void uneCommandeCommenceeGardeLePrixAnnonce() {
        facade.insererArgent(new BigDecimal("3"));
        facade.choisirBoisson(Cafe.NOM);
        facade.getGestionPrix().modifierPrix(Cafe.NOM, new BigDecimal("2.50"));
        assertEquals(new BigDecimal("1.50"), facade.confirmerCommande().vente().montant());
    }

    @Test
    void refuseUnPrixInvalide() {
        GestionPrix gestion = facade.getGestionPrix();
        assertThrows(SaisieInvalideException.class, () -> gestion.modifierPrix(Cafe.NOM, BigDecimal.ZERO));
        assertThrows(SaisieInvalideException.class, () -> gestion.modifierPrix(Cafe.NOM, new BigDecimal("1.52")));
        assertThrows(SaisieInvalideException.class, () -> gestion.modifierPrix("Cola", BigDecimal.ONE));
        assertEquals(new BigDecimal("1.50"), gestion.consulterPrix().get(Cafe.NOM));
        assertEquals(6, gestion.consulterPrix().size());
    }

    @Test
    void consulteLesVentes() {
        vendre(Cafe.NOM);
        vendre(The.NOM);
        vendre(The.NOM);
        GestionVentes gestion = facade.getGestionVentes();
        assertEquals(3, gestion.consulterHistorique().size());
        assertEquals(new BigDecimal("3.90"), gestion.consulterChiffreAffaires());
        assertEquals(Map.of(The.NOM, 2L, Cafe.NOM, 1L), gestion.consulterBoissonsLesPlusVendues());
        assertEquals(The.NOM, gestion.consulterBoissonsLesPlusVendues().keySet().iterator().next());
    }
}
