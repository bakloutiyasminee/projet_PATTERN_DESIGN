package core;

import java.util.Map;

/** Aide de test : le Stock étant un Singleton, il est remis à neuf avant chaque test. */
public final class StockDeTest {

    private StockDeTest() {
    }

    public static Stock neuf() {
        Stock.getInstance().reinitialiser();
        return Stock.getInstance();
    }

    public static int quantite(String article) {
        return Stock.getInstance().getQuantites().get(article);
    }

    /** Retire des unités jusqu'à ce qu'il ne reste que la quantité voulue. */
    public static void laisser(String article, int reste) {
        while (quantite(article) > reste) {
            Stock.getInstance().retirer(article);
        }
    }

    public static Map<String, Integer> quantites() {
        return Stock.getInstance().getQuantites();
    }
}
