package strategy;

import java.math.BigDecimal;
import model.Monnaie;

/** Pattern Strategy : algorithme interchangeable de rendu de monnaie. */
public interface RenduMonnaieStrategy {

    /**
     * Choisit les pièces à rendre sans les retirer de la caisse.
     *
     * @throws exception.MonnaieIndisponibleException si le montant exact ne peut pas être composé
     */
    Monnaie calculerRendu(BigDecimal montant);

    String getNom();
}
