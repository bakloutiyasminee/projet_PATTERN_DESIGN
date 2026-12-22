package core;

import exception.IngredientEpuiseException;
import exception.SaisieInvalideException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import java.util.stream.Collectors;
import model.Cafe;
import model.Chocolat;
import model.Ingredients;
import model.The;
import model.Vente;
import observer.StockEvent;
import observer.StockListener;

/**
 * Pattern Singleton : stock unique, partagé par le client, l'administrateur et
 * les observateurs.
 * L'instance est créée au chargement de la classe, ce que Java garantit sûr
 * entre threads.
 * C'est aussi le sujet du pattern Observer.
 */
public final class Stock {

    public static final int CAPACITE_MAXIMALE = 200;
    private static final Stock INSTANCE = new Stock();
    private static final System.Logger JOURNAL = System.getLogger(Stock.class.getName());

    private final Map<String, Integer> quantites = new LinkedHashMap<>();
    private final List<StockListener> observateurs = new CopyOnWriteArrayList<>();

    private Stock() {
        reinitialiser();
    }

    public static Stock getInstance() {
        return INSTANCE;
    }

    /** Remet le stock de départ, sans observateur. */
    synchronized void reinitialiser() {
        observateurs.clear();
        quantites.clear();
        quantites.put(Cafe.NOM, 20);
        quantites.put(The.NOM, 3);
        quantites.put(Chocolat.NOM, 20);
        quantites.put(Ingredients.SUCRE, 30);
        quantites.put(Ingredients.LAIT, 30);
        quantites.put(Ingredients.EAU, 60);
        quantites.put(Ingredients.GOBELET, 60);
    }

    public void addListener(StockListener observateur) {
        observateurs.add(observateur);
    }

    public synchronized boolean disponible(String nom) {
        return quantites.getOrDefault(nom, 0) > 0;
    }

    /**
     * Premier article dont la quantité ne suffit pas pour cette liste
     * d'ingrédients.
     */
    public synchronized Optional<String> premierManquant(List<String> ingredients) {
        return compter(ingredients).entrySet().stream()
                .filter(e -> quantites.getOrDefault(e.getKey(), 0) < e.getValue())
                .map(Map.Entry::getKey)
                .findFirst();
    }

    public void retirer(String nom) {
        notifier(new StockEvent(retirerTout(List.of(nom)), Optional.empty()));
    }

    /**
     * Retire les ingrédients d'une vente et notifie une seule fois les
     * observateurs.
     */
    public void retirerPourVente(List<String> ingredients, Vente vente) {
        notifier(new StockEvent(retirerTout(ingredients), Optional.of(vente)));
    }

    public void ajouter(String nom, int quantite) {
        notifier(new StockEvent(Map.of(nom, augmenter(nom, quantite)), Optional.empty()));
    }

    public synchronized Map<String, Integer> getQuantites() {
        return new LinkedHashMap<>(quantites);
    }

    /** Retire tous les ingrédients, ou aucun si l'un d'eux manque. */
    private synchronized Map<String, Integer> retirerTout(List<String> ingredients) {
        premierManquant(ingredients).ifPresent(nom -> {
            throw new IngredientEpuiseException(nom);
        });
        Map<String, Integer> modifies = new LinkedHashMap<>();
        compter(ingredients)
                .forEach((nom, nombre) -> modifies.put(nom, quantites.merge(nom, -nombre.intValue(), Integer::sum)));
        return modifies;
    }

    private synchronized int augmenter(String nom, int quantite) {
        if (quantite <= 0) {
            throw new SaisieInvalideException("Quantité invalide : elle doit être supérieure à zéro.");
        }
        int actuelle = quantites.getOrDefault(nom, 0);
        if (quantite > CAPACITE_MAXIMALE - actuelle) {
            throw new SaisieInvalideException("Quantité invalide : la capacité est de "
                    + CAPACITE_MAXIMALE + " unités par article (" + actuelle + " en stock).");
        }
        quantites.put(nom, actuelle + quantite);
        return actuelle + quantite;
    }

    private Map<String, Long> compter(List<String> ingredients) {
        return ingredients.stream()
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()));
    }

    /**
     * Un observateur défaillant ne doit bloquer ni la vente ni les autres
     * observateurs.
     */
    private void notifier(StockEvent evenement) {
        for (StockListener observateur : observateurs) {
            try {
                observateur.onStockChange(evenement);
            } catch (RuntimeException e) {
                JOURNAL.log(System.Logger.Level.ERROR, "Observateur de stock défaillant", e);
            }
        }
    }
}
