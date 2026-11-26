package com.techsolutions.plataforma.pago;

import java.math.BigDecimal;

/** Respuesta uniforme de cualquier pasarela, sin importar su API original. */
public record ResultadoPago(boolean exitoso, String pasarela, String codigoOperacion,
                           BigDecimal montoCobrado, String moneda, String mensaje) { }
