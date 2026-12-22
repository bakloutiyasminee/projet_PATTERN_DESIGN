package patterns;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import factory.CafeFactory;
import factory.ChocolatFactory;
import factory.CreateurBoisson;
import factory.TheFactory;
import java.math.BigDecimal;
import model.Boisson;
import model.Cafe;
import model.Chocolat;
import model.Tarifs;
import model.The;
import org.junit.jupiter.api.Test;

class FactoryMethodTest {

    private final Tarifs tarifs = new Tarifs();

    private void verifier(CreateurBoisson createur, Class<? extends Boisson> type, String nom, String prix) {
        Boisson boisson = createur.creerBoisson();
        assertInstanceOf(type, boisson);
        assertEquals(nom, boisson.getNom());
        assertEquals(new BigDecimal(prix), boisson.getPrix());
        assertNotSame(boisson, createur.creerBoisson());
    }

    @Test
    void chaqueFactoryCreeSaBoisson() {
        verifier(new CafeFactory(tarifs), Cafe.class, "Café", "1.50");
        verifier(new TheFactory(tarifs), The.class, "Thé", "1.20");
        verifier(new ChocolatFactory(tarifs), Chocolat.class, "Chocolat", "1.80");
    }

    @Test
    void utiliseLePrixEnVigueur() {
        tarifs.modifier(Cafe.NOM, new BigDecimal("2"));
        assertEquals(new BigDecimal("2.00"), new CafeFactory(tarifs).creerBoisson().getPrix());
    }
}
