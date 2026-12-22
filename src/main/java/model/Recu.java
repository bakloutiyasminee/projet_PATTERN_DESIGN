package model;

/** Résultat d'une commande réussie : la vente et la monnaie rendue. */
public record Recu(Vente vente, Monnaie monnaie) {
}
