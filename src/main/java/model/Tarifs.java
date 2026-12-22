package model;

import exception.SaisieInvalideException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Seul endroit où les prix sont définis et modifiés. */
public class Tarifs {

    private final Map<String, BigDecimal> prix = new LinkedHashMap<>();

    public Tarifs() {
        prix.put(Cafe.NOM, new BigDecimal("1.50"));
        prix.put(The.NOM, new BigDecimal("1.20"));
        prix.put(Chocolat.NOM, new BigDecimal("1.80"));
        prix.put(Options.SUCRE, new BigDecimal("0.20"));
        prix.put(Options.LAIT, new BigDecimal("0.30"));
        prix.put(Options.DOUBLE_DOSE, new BigDecimal("0.50"));
    }

    public synchronized BigDecimal prixDe(String article) {
        BigDecimal valeur = prix.get(article);
        if (valeur == null) {
            throw new SaisieInvalideException("Article inconnu : " + article + ".");
        }
        return valeur;
    }

    public synchronized void modifier(String article, BigDecimal nouveauPrix) {
        prixDe(article);
        prix.put(article, Montants.valider(nouveauPrix));
    }

    public synchronized Map<String, BigDecimal> getTous() {
        return new LinkedHashMap<>(prix);
    }
}
