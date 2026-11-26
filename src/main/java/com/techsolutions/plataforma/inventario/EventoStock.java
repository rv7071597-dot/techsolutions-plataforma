package com.techsolutions.plataforma.inventario;

import java.time.LocalDateTime;

/** Información que el sujeto envía a los observadores cuando el stock cae bajo el mínimo. */
public record EventoStock(String codigoProducto, String nombreProducto, int stockActual, int stockMinimo, LocalDateTime fecha) { }
