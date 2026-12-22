package model;

import java.math.BigDecimal;
import java.util.List;

/** Partie commune aux boissons sans option. */
public abstract class BoissonSimple implements Boisson {

    private final String nom;
    private final String description;
    private final BigDecimal prix;

    protected BoissonSimple(String nom, String description, BigDecimal prix) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public BigDecimal getPrix() {
        return prix;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public List<String> getIngredients() {
        return List.of(nom, Ingredients.EAU, Ingredients.GOBELET);
    }
}
