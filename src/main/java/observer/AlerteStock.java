package observer;

import java.util.LinkedHashMap;
import java.util.Map;

/** Observateur qui tient à jour la liste des articles dont le stock est faible. */
public class AlerteStock implements StockListener {

    public static final int SEUIL = 5;

    private final Map<String, Integer> alertes = new LinkedHashMap<>();

    @Override
    public synchronized void onStockChange(StockEvent evenement) {
        evenement.quantites().forEach((article, quantite) -> {
            if (quantite <= SEUIL) {
                alertes.put(article, quantite);
            } else {
                alertes.remove(article);
            }
        });
    }

    /** Articles en alerte et leur quantité restante. */
    public synchronized Map<String, Integer> getAlertes() {
        return new LinkedHashMap<>(alertes);
    }
}
