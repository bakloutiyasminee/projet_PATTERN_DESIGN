package observer;

import java.util.Map;
import java.util.Optional;
import model.Vente;

/**
 * Changement du stock.
 *
 * @param quantites nouvelles quantités des seuls articles modifiés
 * @param vente     vente à l'origine du changement, absente pour un simple mouvement de stock
 */
public record StockEvent(Map<String, Integer> quantites, Optional<Vente> vente) {
}
