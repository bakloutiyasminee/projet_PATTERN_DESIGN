package admin;

import java.math.BigDecimal;
import java.util.Map;
import model.Tarifs;

/** Gestion des prix des boissons et des options par l'administrateur. */
public class GestionPrix {

    private final Tarifs tarifs;

    public GestionPrix(Tarifs tarifs) {
        this.tarifs = tarifs;
    }

    public Map<String, BigDecimal> consulterPrix() {
        return tarifs.getTous();
    }

    /** S'applique aux prochains choix ; une commande déjà commencée garde le prix annoncé au client. */
    public void modifierPrix(String article, BigDecimal prix) {
        tarifs.modifier(article, prix);
    }
}
