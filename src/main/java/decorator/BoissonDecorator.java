package decorator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import model.Boisson;

/** Pattern Decorator : enveloppe une boisson et lui ajoute un prix, une description et un ingrédient. */
public abstract class BoissonDecorator implements Boisson {

    private final Boisson boisson;
    private final String option;
    private final BigDecimal supplement;
    private final String ingredient;

    protected BoissonDecorator(Boisson boisson, String option, BigDecimal supplement, String ingredient) {
        this.boisson = boisson;
        this.option = option;
        this.supplement = supplement;
        this.ingredient = ingredient;
    }

    @Override
    public String getNom() {
        return boisson.getNom();
    }

    @Override
    public BigDecimal getPrix() {
        return boisson.getPrix().add(supplement);
    }

    @Override
    public String getDescription() {
        return boisson.getDescription() + " + " + option;
    }

    @Override
    public List<String> getIngredients() {
        List<String> ingredients = new ArrayList<>(boisson.getIngredients());
        ingredients.add(ingredient);
        return ingredients;
    }
}
