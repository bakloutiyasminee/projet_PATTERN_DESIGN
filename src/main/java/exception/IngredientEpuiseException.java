package exception;

public class IngredientEpuiseException extends DistributeurException {

    public IngredientEpuiseException(String ingredient) {
        super("Ingrédient épuisé : " + ingredient + " (quantité restante insuffisante).");
    }
}
