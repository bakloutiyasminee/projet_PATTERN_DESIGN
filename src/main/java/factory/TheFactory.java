package factory;

import model.Boisson;
import model.The;
import model.Tarifs;

public class TheFactory extends CreateurBoisson {

    public TheFactory(Tarifs tarifs) {
        super(The.NOM, tarifs);
    }

    @Override
    public Boisson creerBoisson() {
        return new The(prixActuel());
    }
}
