package admin;

import observer.AlerteStock;

public enum NiveauStock {
    NORMAL("Normal"), FAIBLE("Faible"), EPUISE("Épuisé");

    private final String libelle;

    NiveauStock(String libelle) {
        this.libelle = libelle;
    }

    static NiveauStock de(int quantite) {
        if (quantite == 0) {
            return EPUISE;
        }
        return quantite <= AlerteStock.SEUIL ? FAIBLE : NORMAL;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
