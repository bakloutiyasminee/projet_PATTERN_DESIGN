package maintenance;

import core.Distributeur;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import model.Caisse;
import model.Montants;
import model.Piece;
import observer.AlerteStock;

/** Contrôle la machine à partir de ses données réelles. */
public class Diagnostic {

    public static final int SEUIL_PIECES = 5;

    private final Distributeur distributeur;
    private final Caisse caisse;
    private final AlerteStock alerteStock;
    private final CompteurEntretien compteur;

    public Diagnostic(Distributeur distributeur, Caisse caisse, AlerteStock alerteStock, CompteurEntretien compteur) {
        this.distributeur = distributeur;
        this.caisse = caisse;
        this.alerteStock = alerteStock;
        this.compteur = compteur;
    }

    public List<Controle> effectuer() {
        List<Controle> controles = new ArrayList<>(controlerPannes());
        controles.add(controlerStock());
        controles.add(controlerMonnaie());
        controles.add(controlerEntretien());
        return controles;
    }

    private List<Controle> controlerPannes() {
        List<String> pannes = distributeur.getPannes();
        if (pannes.isEmpty()) {
            return List.of(new Controle("Mécanisme", Niveau.OK, "Aucune panne signalée"));
        }
        return pannes.stream().map(p -> new Controle("Mécanisme", Niveau.BLOQUANT, p)).toList();
    }

    private Controle controlerStock() {
        Map<String, Integer> alertes = alerteStock.getAlertes();
        String detail = alertes.entrySet().stream()
                .map(e -> e.getKey() + " (" + e.getValue() + ")")
                .collect(Collectors.joining(", "));
        return controle("Stock", alertes.isEmpty(), "Quantités suffisantes", "Stock faible : " + detail);
    }

    private Controle controlerMonnaie() {
        List<Map.Entry<Piece, Integer>> faibles = caisse.getPieces().entrySet().stream()
                .filter(e -> e.getValue() < SEUIL_PIECES)
                .toList();
        String detail = faibles.stream()
                .map(e -> Montants.formater(e.getKey().getValeur()) + " (" + e.getValue() + ")")
                .collect(Collectors.joining(", "));
        return controle("Monnaie", faibles.isEmpty(), "Réserve de pièces suffisante", "Pièces à recharger : " + detail);
    }

    private Controle controlerEntretien() {
        int boissons = compteur.getBoissons();
        String detail = boissons + " boisson(s) depuis le dernier nettoyage";
        return controle("Entretien", boissons < CompteurEntretien.SEUIL_NETTOYAGE,
                detail, "Nettoyage à faire : " + detail);
    }

    private Controle controle(String element, boolean correct, String siCorrect, String sinon) {
        return new Controle(element, correct ? Niveau.OK : Niveau.AVERTISSEMENT, correct ? siCorrect : sinon);
    }
}
