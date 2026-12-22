package model;

import java.math.BigDecimal;

public class The extends BoissonSimple {

    public static final String NOM = "Thé";

    public The(BigDecimal prix) {
        super(NOM, "Thé à la menthe", prix);
    }
}
