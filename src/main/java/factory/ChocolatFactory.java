package factory;

import model.Boisson;
import model.Chocolat;
import model.Tarifs;

public class ChocolatFactory extends CreateurBoisson {

    public ChocolatFactory(Tarifs tarifs) {
        super(Chocolat.NOM, tarifs);
    }

    @Override
    public Boisson creerBoisson() {
        return new Chocolat(prixActuel());
    }
}
