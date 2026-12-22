package patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.Stock;
import core.StockDeTest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.Cafe;
import model.Ingredients;
import model.The;
import model.Vente;
import observer.AlerteStock;
import observer.Comptabilite;
import observer.StockEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ObserverTest {

    private Stock stock;

    @BeforeEach
    void preparer() {
        stock = StockDeTest.neuf();
    }

    private void vendre(String boisson, String prix) {
        stock.retirerPourVente(List.of(boisson, Ingredients.GOBELET),
                new Vente(LocalDateTime.now(), boisson, boisson, new BigDecimal(prix)));
    }

    @Test
    void notifieApresChaqueAjoutRetraitEtVente() {
        List<StockEvent> recus = new ArrayList<>();
        stock.addListener(recus::add);

        stock.ajouter(Cafe.NOM, 5);
        stock.retirer(Cafe.NOM);
        vendre(Cafe.NOM, "1.50");

        assertEquals(3, recus.size());
        assertEquals(Map.of(Cafe.NOM, 25), recus.get(0).quantites());
        assertEquals(Map.of(Cafe.NOM, 24), recus.get(1).quantites());
        assertEquals(Map.of(Cafe.NOM, 23, Ingredients.GOBELET, 59), recus.get(2).quantites());
        assertTrue(recus.get(1).vente().isEmpty());
        assertTrue(recus.get(2).vente().isPresent());
    }

    @Test
    void alerteDeclencheeAuSeuilPuisLevee() {
        AlerteStock alerte = new AlerteStock();
        stock.addListener(alerte);

        StockDeTest.laisser(The.NOM, AlerteStock.SEUIL + 1);
        assertTrue(alerte.getAlertes().isEmpty());
        stock.retirer(The.NOM);
        assertEquals(Map.of(The.NOM, AlerteStock.SEUIL), alerte.getAlertes());
        stock.ajouter(The.NOM, 10);
        assertTrue(alerte.getAlertes().isEmpty());
    }

    @Test
    void comptabiliteCalculeChiffreEtClassement() {
        Comptabilite comptabilite = new Comptabilite();
        stock.addListener(comptabilite);

        vendre(Cafe.NOM, "1.50");
        vendre(The.NOM, "1.20");
        vendre(The.NOM, "1.40");
        stock.ajouter(Cafe.NOM, 1);

        assertEquals(3, comptabilite.getHistorique().size());
        assertEquals(new BigDecimal("4.10"), comptabilite.getChiffreAffaires());
        assertEquals(List.of(The.NOM, Cafe.NOM), List.copyOf(comptabilite.getClassement().keySet()));
        assertEquals(2L, comptabilite.getClassement().get(The.NOM));
    }

    @Test
    void unObservateurDefaillantNeBloquePasLesAutres() {
        Comptabilite comptabilite = new Comptabilite();
        stock.addListener(evenement -> {
            throw new IllegalStateException("erreur volontaire du test");
        });
        stock.addListener(comptabilite);

        vendre(Cafe.NOM, "1.50");

        assertEquals(1, comptabilite.getHistorique().size());
    }
}
