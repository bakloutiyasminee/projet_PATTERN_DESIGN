package decorator;

import java.math.BigDecimal;
import model.Boisson;
import model.Ingredients;
import model.Options;

public class Lait extends BoissonDecorator {

    public Lait(Boisson boisson, BigDecimal supplement) {
        super(boisson, Options.LAIT, supplement, Ingredients.LAIT);
    }
}
