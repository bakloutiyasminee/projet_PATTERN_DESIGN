package model;

import java.math.BigDecimal;

public class Chocolat extends BoissonSimple {

    public static final String NOM = "Chocolat";

    public Chocolat(BigDecimal prix) {
        super(NOM, "Chocolat chaud", prix);
    }
}
