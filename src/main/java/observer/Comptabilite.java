package observer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import model.Montants;
import model.Vente;

/** Observateur qui enregistre les ventes ; les autres mouvements de stock sont ignorés. */
public class Comptabilite implements StockListener {

    private final List<Vente> ventes = new ArrayList<>();

    @Override
    public synchronized void onStockChange(StockEvent evenement) {
        evenement.vente().ifPresent(ventes::add);
    }

    public synchronized List<Vente> getHistorique() {
        return List.copyOf(ventes);
    }

    public synchronized BigDecimal getChiffreAffaires() {
        return ventes.stream().map(Vente::montant).reduce(Montants.ZERO, BigDecimal::add);
    }

    /** Nombre de ventes par boisson, de la plus vendue à la moins vendue. */
    public synchronized Map<String, Long> getClassement() {
        Map<String, Long> totaux = ventes.stream()
                .collect(Collectors.groupingBy(Vente::boisson, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> classement = new LinkedHashMap<>();
        totaux.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .forEach(e -> classement.put(e.getKey(), e.getValue()));
        return classement;
    }
}
