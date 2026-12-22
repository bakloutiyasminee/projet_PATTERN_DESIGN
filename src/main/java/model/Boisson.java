package model;

import java.math.BigDecimal;
import java.util.List;

/** Boisson commandable, simple ou personnalisée par des options. */
public interface Boisson {

    String getNom();

    BigDecimal getPrix();

    String getDescription();

    /** Articles du stock consommés ; un article cité deux fois est consommé deux fois. */
    List<String> getIngredients();
}
