package maintenance;

import observer.StockEvent;
import observer.StockListener;

/** Observateur qui compte les boissons distribuées depuis le dernier nettoyage. */
public class CompteurEntretien implements StockListener {

    public static final int SEUIL_NETTOYAGE = 25;

    private int boissons;

    @Override
    public synchronized void onStockChange(StockEvent evenement) {
        if (evenement.vente().isPresent()) {
            boissons++;
        }
    }

    public synchronized int getBoissons() {
        return boissons;
    }

    public synchronized void remettreAZero() {
        boissons = 0;
    }
}
