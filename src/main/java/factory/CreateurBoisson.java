package factory;

import java.math.BigDecimal;
import model.Boisson;
import model.Tarifs;

/** Pattern Factory Method : chaque créateur concret décide de la boisson à fabriquer. */
public abstract class CreateurBoisson {

    private final String nom;
    private final Tarifs tarifs;

    protected CreateurBoisson(String nom, Tarifs tarifs) {
        this.nom = nom;
        this.tarifs = tarifs;
    }

    /** La méthode de fabrication. */
    public abstract Boisson creerBoisson();

    public String getNom() {
        return nom;
    }

    protected BigDecimal prixActuel() {
        return tarifs.prixDe(nom);
    }
}
