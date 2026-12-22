package patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import core.Stock;
import core.StockDeTest;
import exception.IngredientEpuiseException;
import exception.SaisieInvalideException;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;
import model.Cafe;
import model.Ingredients;
import model.Montants;
import model.Vente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SingletonStockTest {

    private Stock stock;

    @BeforeEach
    void preparer() {
        stock = StockDeTest.neuf();
    }

    @Test
    void uneSeuleInstanceMemeEntrePlusieursThreads() {
        Set<Stock> instances = ConcurrentHashMap.newKeySet();
        IntStream.range(0, 200).parallel().forEach(i -> instances.add(Stock.getInstance()));
        assertEquals(1, instances.size());
        assertTrue(Modifier.isPrivate(Stock.class.getDeclaredConstructors()[0].getModifiers()));
    }

    @Test
    void ajouteRetireEtIndiqueLaDisponibilite() {
        stock.ajouter(Cafe.NOM, 5);
        assertEquals(25, StockDeTest.quantite(Cafe.NOM));
        StockDeTest.laisser(Cafe.NOM, 0);
        assertFalse(stock.disponible(Cafe.NOM));
        assertThrows(IngredientEpuiseException.class, () -> stock.retirer(Cafe.NOM));
        assertEquals(0, StockDeTest.quantite(Cafe.NOM));
    }

    @Test
    void refuseLesQuantitesInvalides() {
        assertThrows(SaisieInvalideException.class, () -> stock.ajouter(Cafe.NOM, 0));
        assertThrows(SaisieInvalideException.class, () -> stock.ajouter(Cafe.NOM, -3));
        assertThrows(SaisieInvalideException.class, () -> stock.ajouter(Cafe.NOM, Integer.MAX_VALUE));
        assertEquals(20, StockDeTest.quantite(Cafe.NOM));
    }

    @Test
    void unRetraitIncompletNeModifieRien() {
        StockDeTest.laisser(Ingredients.LAIT, 0);
        Map<String, Integer> avant = StockDeTest.quantites();
        Vente vente = new Vente(LocalDateTime.now(), Cafe.NOM, "test", Montants.ZERO);
        assertThrows(IngredientEpuiseException.class,
                () -> stock.retirerPourVente(List.of(Cafe.NOM, Ingredients.LAIT), vente));
        assertEquals(avant, StockDeTest.quantites());
    }

    @Test
    void lesRetraitsConcurrentsNePerdentAucuneUnite() {
        stock.ajouter(Cafe.NOM, 180);
        IntStream.range(0, 150).parallel().forEach(i -> stock.retirer(Cafe.NOM));
        assertEquals(50, StockDeTest.quantite(Cafe.NOM));
    }
}
