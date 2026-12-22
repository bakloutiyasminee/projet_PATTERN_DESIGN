package observer;

/** Pattern Observer : contrat des objets informés des changements du stock. */
@FunctionalInterface
public interface StockListener {

    void onStockChange(StockEvent evenement);
}
