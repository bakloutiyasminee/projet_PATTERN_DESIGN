package model;

import java.math.BigDecimal;

/** Ligne du menu présentée au client : une boisson ou une option. */
public record ArticleMenu(String nom, String description, BigDecimal prix, boolean disponible) {
}
