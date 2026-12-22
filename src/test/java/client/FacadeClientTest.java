package client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.Stock;
import core.StockDeTest;
import exception.BoissonIndisponibleException;
import exception.CreditInsuffisantException;
import exception.IngredientEpuiseException;
import exception.OperationImpossibleException;
import exception.SaisieInvalideException;
import facade.DistributeurFacade;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.ArticleMenu;
import model.Cafe;
import model.Chocolat;
import model.Ingredients;
import model.Monnaie;
import model.Montants;
import model.Options;
import model.Recu;
import model.The;
import observer.StockEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FacadeClientTest {

    private DistributeurFacade facade;

    @BeforeEach
    void preparer() {
        StockDeTest.neuf();
        facade = new DistributeurFacade(boisson -> { });
    }

    private static BigDecimal dt(String montant) {
        return new BigDecimal(montant);
    }

    private boolean disponible(List<ArticleMenu> menu, String nom) {
        return menu.stream().filter(a -> a.nom().equals(nom)).findFirst().orElseThrow().disponible();
    }

    @Test
    void leMenuEstVisibleAvantToutPaiement() {
        assertEquals(Montants.ZERO, facade.getCredit());
        assertEquals(List.of(
                new ArticleMenu("Café", "Café expresso", dt("1.50"), true),
                new ArticleMenu("Thé", "Thé à la menthe", dt("1.20"), true),
                new ArticleMenu("Chocolat", "Chocolat chaud", dt("1.80"), true)), facade.afficherBoissons());
        assertEquals(List.of(dt("0.20"), dt("0.30"), dt("0.50")),
                facade.afficherOptions().stream().map(ArticleMenu::prix).toList());
    }

    /** Scénario complet demandé (section 13 du cahier des charges). */
    @Test
    void scenarioCompletDAchat() {
        List<StockEvent> notifications = new ArrayList<>();
        Stock.getInstance().addListener(notifications::add);
        BigDecimal caisseAvant = new Monnaie(facade.getPieces()).total();

        facade.insererArgent(dt("3"));
        facade.choisirBoisson(Cafe.NOM);
        facade.ajouterOption(Options.SUCRE);
        facade.ajouterOption(Options.DOUBLE_DOSE);
        assertEquals(dt("2.20"), facade.getCommande().orElseThrow().prixTotal());
        Recu recu = facade.confirmerCommande();

        assertEquals(dt("0.80"), recu.monnaie().total());
        assertEquals("Café expresso + Sucre + Double dose", recu.vente().description());
        assertEquals(Map.of("Café", 18, "Thé", 20, "Chocolat", 20, "Sucre", 29, "Lait", 30, "Eau", 59,
                "Gobelet", 59), StockDeTest.quantites());
        assertEquals(1, facade.getGestionVentes().consulterHistorique().size());
        assertEquals(dt("2.20"), facade.getGestionVentes().consulterChiffreAffaires());
        assertEquals(1, notifications.size());
        assertEquals(recu.vente(), notifications.get(0).vente().orElseThrow());
        assertEquals("En attente", facade.getEtat());
        assertEquals(Montants.ZERO, facade.getCredit());
        assertTrue(facade.getCommande().isEmpty());
        assertEquals(caisseAvant.add(dt("2.20")), new Monnaie(facade.getPieces()).total());
    }

    @Test
    void lAnnulationRembourseSansVenteNiMouvementDeStock() {
        Map<String, Integer> stockAvant = StockDeTest.quantites();
        facade.insererArgent(dt("2"));
        facade.insererArgent(dt("1.35"));
        facade.choisirBoisson(The.NOM);
        facade.ajouterOption(Options.LAIT);

        assertEquals(dt("3.35"), facade.annulerCommande().total());

        assertEquals(Montants.ZERO, facade.getCredit());
        assertTrue(facade.getCommande().isEmpty());
        assertTrue(facade.getGestionVentes().consulterHistorique().isEmpty());
        assertEquals(stockAvant, StockDeTest.quantites());
        assertEquals("En attente", facade.getEtat());
    }

    @Test
    void choixRefuseSansPaiementOuSansCreditSuffisant() {
        assertThrows(OperationImpossibleException.class, () -> facade.choisirBoisson(Cafe.NOM));
        facade.insererArgent(dt("1"));
        String message = assertThrows(CreditInsuffisantException.class,
                () -> facade.choisirBoisson(Cafe.NOM)).getMessage();
        assertTrue(message.contains("il manque 0,50 DT"), message);
        assertTrue(facade.getCommande().isEmpty());
        assertEquals(dt("1.00"), facade.getCredit());
    }

    @Test
    void confirmationRefuseeSiLesOptionsDepassentLeCreditPuisAccepteeApresComplement() {
        facade.insererArgent(dt("1.50"));
        facade.choisirBoisson(Cafe.NOM);
        facade.ajouterOption(Options.LAIT);
        assertThrows(CreditInsuffisantException.class, facade::confirmerCommande);
        assertEquals("Argent inséré", facade.getEtat());
        assertEquals(20, StockDeTest.quantite(Cafe.NOM));

        facade.insererArgent(dt("0.30"));
        assertEquals(Montants.ZERO, facade.confirmerCommande().monnaie().total());
    }

    @Test
    void confirmationRefuseeSansBoisson() {
        facade.insererArgent(dt("2"));
        assertThrows(OperationImpossibleException.class, facade::confirmerCommande);
        assertThrows(OperationImpossibleException.class, () -> facade.ajouterOption(Options.SUCRE));
        assertEquals(dt("2.00"), facade.getCredit());
    }

    @Test
    void uneBoissonEpuiseeNEstPlusCommandable() {
        StockDeTest.laisser(Chocolat.NOM, 0);
        assertFalse(disponible(facade.afficherBoissons(), Chocolat.NOM));
        assertTrue(disponible(facade.afficherBoissons(), Cafe.NOM));
        facade.insererArgent(dt("5"));
        assertThrows(BoissonIndisponibleException.class, () -> facade.choisirBoisson(Chocolat.NOM));
    }

    @Test
    void unIngredientEpuiseEstRefuseSansToucherLaCommande() {
        StockDeTest.laisser(Ingredients.LAIT, 0);
        assertFalse(disponible(facade.afficherOptions(), Options.LAIT));
        facade.insererArgent(dt("5"));
        facade.choisirBoisson(Cafe.NOM);
        assertThrows(IngredientEpuiseException.class, () -> facade.ajouterOption(Options.LAIT));
        assertEquals(dt("1.50"), facade.getCommande().orElseThrow().prixTotal());
    }

    @Test
    void laDoubleDoseExigeDeuxUnites() {
        StockDeTest.laisser(Cafe.NOM, 1);
        facade.insererArgent(dt("5"));
        facade.choisirBoisson(Cafe.NOM);
        assertThrows(IngredientEpuiseException.class, () -> facade.ajouterOption(Options.DOUBLE_DOSE));
    }

    @Test
    void sansGobeletAucuneBoissonNEstDisponible() {
        StockDeTest.laisser(Ingredients.GOBELET, 0);
        assertTrue(facade.afficherBoissons().stream().noneMatch(ArticleMenu::disponible));
        facade.insererArgent(dt("5"));
        assertThrows(IngredientEpuiseException.class, () -> facade.choisirBoisson(Cafe.NOM));
    }

    @Test
    void ruptureEntreLeChoixEtLaConfirmation() {
        facade.insererArgent(dt("2"));
        facade.choisirBoisson(Cafe.NOM);
        StockDeTest.laisser(Cafe.NOM, 0);
        assertThrows(IngredientEpuiseException.class, facade::confirmerCommande);
        assertEquals(dt("2.00"), facade.annulerCommande().total());
    }

    @Test
    void ruptureSurvenuePendantLaPreparation() {
        facade = new DistributeurFacade(boisson -> StockDeTest.laisser(Cafe.NOM, 0));
        facade.insererArgent(dt("2"));
        facade.choisirBoisson(Cafe.NOM);
        assertThrows(RuntimeException.class, facade::confirmerCommande);
        assertEquals(Montants.ZERO, facade.getCredit());
        assertTrue(facade.getGestionVentes().consulterHistorique().isEmpty());
        assertEquals(60, StockDeTest.quantite(Ingredients.GOBELET));
    }

    @Test
    void changerDeBoissonReinitialiseLesOptions() {
        facade.insererArgent(dt("5"));
        facade.choisirBoisson(Cafe.NOM);
        facade.ajouterOption(Options.SUCRE);
        facade.choisirBoisson(The.NOM);
        assertEquals("Thé", facade.getCommande().orElseThrow().boisson());
        assertEquals(dt("1.20"), facade.getCommande().orElseThrow().prixTotal());
        assertTrue(facade.getCommande().orElseThrow().options().isEmpty());
    }

    @Test
    void refuseLesNomsInconnus() {
        facade.insererArgent(dt("5"));
        assertThrows(SaisieInvalideException.class, () -> facade.choisirBoisson("Cola"));
        facade.choisirBoisson(Cafe.NOM);
        assertThrows(SaisieInvalideException.class, () -> facade.ajouterOption("Miel"));
        assertThrows(SaisieInvalideException.class, () -> facade.choisirStrategie("Autre"));
    }

    @Test
    void changerDeStrategieConserveUnRenduExact() {
        for (String strategie : facade.getStrategies()) {
            facade.choisirStrategie(strategie);
            assertEquals(strategie, facade.getStrategie());
            for (int i = 0; i < 5; i++) {
                facade.insererArgent(dt("5"));
                facade.choisirBoisson(The.NOM);
                assertEquals(dt("3.80"), facade.confirmerCommande().monnaie().total());
            }
        }
    }

    /** On vend jusqu'à épuisement : l'argent et le stock doivent rester cohérents. */
    @Test
    void venteJusquAEpuisement() {
        BigDecimal caisseAvant = new Monnaie(facade.getPieces()).total();
        int ventes = 0;
        while (disponible(facade.afficherBoissons(), Cafe.NOM)) {
            facade.insererArgent(dt("2"));
            facade.choisirBoisson(Cafe.NOM);
            assertEquals(dt("0.50"), facade.confirmerCommande().monnaie().total());
            ventes++;
        }
        assertEquals(20, ventes);
        assertEquals(0, StockDeTest.quantite(Cafe.NOM));
        assertEquals(20, facade.getGestionVentes().consulterHistorique().size());
        assertEquals(dt("30.00"), facade.getGestionVentes().consulterChiffreAffaires());
        assertEquals(caisseAvant.add(dt("30.00")), new Monnaie(facade.getPieces()).total());
    }
}
