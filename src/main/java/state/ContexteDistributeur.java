package state;

import java.math.BigDecimal;
import model.Monnaie;
import model.Recu;

/** Actions que la machine met à la disposition de ses états, et d'eux seuls. */
public interface ContexteDistributeur {

    void crediter(BigDecimal montant);

    void selectionnerBoisson(String nom);

    void personnaliser(String option);

    /** Vérifie le crédit, le stock et la monnaie, puis confirme la commande. */
    void confirmerCommande();

    /** Met à jour le stock, encaisse et rend la monnaie. */
    Recu livrerCommande();

    /** Annule la commande éventuelle et rend tout le crédit. */
    Monnaie rembourser();

    void changerEtat(EtatDistributeur nouvelEtat);
}
