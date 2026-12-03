package com.nicky.model.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Dinero {
    private Dinero() {
    }

    public static BigDecimal redondear(BigDecimal monto) {
        return monto.setScale(2, RoundingMode.HALF_UP);
    }
}
