package decorator;

import java.math.BigDecimal;
import model.Boisson;
import model.Ingredients;
import model.Options;

public class Sucre extends BoissonDecorator {

    public Sucre(Boisson boisson, BigDecimal supplement) {
        super(boisson, Options.SUCRE, supplement, Ingredients.SUCRE);
    }
}
