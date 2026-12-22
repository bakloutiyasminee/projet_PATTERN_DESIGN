package admin;

import core.Stock;
import exception.SaisieInvalideException;
import java.util.List;
import java.util.Map;
import observer.AlerteStock;

/** Gestion des quantités par l'administrateur. */
public class GestionStock {

    private final Stock stock;
    private final AlerteStock alerteStock;

    public GestionStock(Stock stock, AlerteStock alerteStock) {
        this.stock = stock;
        this.alerteStock = alerteStock;
    }

    public List<ArticleStock> consulterStock() {
        return enLignes(stock.getQuantites());
    }

    /** Articles faibles ou épuisés signalés par l'observateur {@link AlerteStock}. */
    public List<ArticleStock> consulterAlertes() {
        return enLignes(alerteStock.getAlertes());
    }

    public void ajouter(String nom, int quantite) {
        if (!stock.getQuantites().containsKey(nom)) {
            throw new SaisieInvalideException("Article inconnu : " + nom + ".");
        }
        stock.ajouter(nom, quantite);
    }

    private List<ArticleStock> enLignes(Map<String, Integer> quantites) {
        return quantites.entrySet().stream()
                .map(e -> new ArticleStock(e.getKey(), e.getValue(), NiveauStock.de(e.getValue())))
                .toList();
    }
}
