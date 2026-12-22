package patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;

import core.Catalogue;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import model.Boisson;
import model.Cafe;
import model.Ingredients;
import model.Options;
import model.Tarifs;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DecoratorTest {

    private final Catalogue catalogue = new Catalogue(new Tarifs());

    private Boisson cafeAvec(String... options) {
        Boisson boisson = catalogue.creerBoisson(Cafe.NOM);
        for (String option : options) {
            boisson = catalogue.decorer(boisson, option);
        }
        return boisson;
    }

    @Test
    void cafeSucreDoubleDoseCoute220() {
        Boisson boisson = cafeAvec(Options.SUCRE, Options.DOUBLE_DOSE);
        assertEquals(new BigDecimal("2.20"), boisson.getPrix());
        assertEquals("Café expresso + Sucre + Double dose", boisson.getDescription());
        assertEquals("Café", boisson.getNom());
    }

    @ParameterizedTest
    @CsvSource({
        "Sucre,Lait,Double dose", "Sucre,Double dose,Lait", "Lait,Sucre,Double dose",
        "Lait,Double dose,Sucre", "Double dose,Sucre,Lait", "Double dose,Lait,Sucre"})
    void lOrdreDesOptionsNeChangePasLePrix(String a, String b, String c) {
        assertEquals(new BigDecimal("2.50"), cafeAvec(a, b, c).getPrix());
    }

    @Test
    void chaqueOptionAjouteSonIngredient() {
        List<String> ingredients = cafeAvec(Options.SUCRE, Options.LAIT, Options.DOUBLE_DOSE).getIngredients();
        assertEquals(6, ingredients.size());
        assertEquals(2, Collections.frequency(ingredients, Cafe.NOM));
        assertEquals(1, Collections.frequency(ingredients, Ingredients.SUCRE));
        assertEquals(1, Collections.frequency(ingredients, Ingredients.LAIT));
        assertEquals(1, Collections.frequency(ingredients, Ingredients.GOBELET));
    }
}
