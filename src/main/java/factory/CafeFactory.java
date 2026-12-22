package factory;

import model.Boisson;
import model.Cafe;
import model.Tarifs;

public class CafeFactory extends CreateurBoisson {

    public CafeFactory(Tarifs tarifs) {
        super(Cafe.NOM, tarifs);
    }

    @Override
    public Boisson creerBoisson() {
        return new Cafe(prixActuel());
    }
}
