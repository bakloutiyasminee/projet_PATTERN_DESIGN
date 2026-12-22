package decorator;

import java.math.BigDecimal;
import model.Boisson;
import model.Options;

/** Consomme une deuxième dose du produit de base (café, thé ou chocolat). */
public class DoubleDose extends BoissonDecorator {

    public DoubleDose(Boisson boisson, BigDecimal supplement) {
        super(boisson, Options.DOUBLE_DOSE, supplement, boisson.getNom());
    }
}
