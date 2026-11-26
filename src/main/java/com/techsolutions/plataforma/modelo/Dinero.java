package com.techsolutions.plataforma.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Utilidad para importes: siempre 2 decimales con redondeo HALF_UP. */
public final class Dinero {
    private Dinero() { }

    public static BigDecimal redondear(BigDecimal v) {
        return v == null ? BigDecimal.ZERO.setScale(2) : v.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal de(String v) { return redondear(new BigDecimal(v)); }
}
