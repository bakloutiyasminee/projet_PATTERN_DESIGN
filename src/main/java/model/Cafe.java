package model;

import java.math.BigDecimal;

public class Cafe extends BoissonSimple {

    public static final String NOM = "Café";

    public Cafe(BigDecimal prix) {
        super(NOM, "Café expresso", prix);
    }
}
