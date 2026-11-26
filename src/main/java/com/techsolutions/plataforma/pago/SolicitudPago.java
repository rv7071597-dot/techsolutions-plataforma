package com.techsolutions.plataforma.pago;

import java.math.BigDecimal;

/** Datos de un cobro en soles (PEN) que el sistema envía a cualquier pasarela. */
public record SolicitudPago(String pedidoId, BigDecimal montoSoles, String cuenta, String concepto) { }
