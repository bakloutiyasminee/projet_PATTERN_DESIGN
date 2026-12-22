package admin;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import model.Vente;
import observer.Comptabilite;

/** Consultation des ventes par l'administrateur. */
public class GestionVentes {

    private final Comptabilite comptabilite;

    public GestionVentes(Comptabilite comptabilite) {
        this.comptabilite = comptabilite;
    }

    public List<Vente> consulterHistorique() {
        return comptabilite.getHistorique();
    }

    public BigDecimal consulterChiffreAffaires() {
        return comptabilite.getChiffreAffaires();
    }

    public Map<String, Long> consulterBoissonsLesPlusVendues() {
        return comptabilite.getClassement();
    }
}
