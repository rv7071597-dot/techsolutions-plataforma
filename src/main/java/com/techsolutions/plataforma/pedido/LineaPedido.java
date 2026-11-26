package com.techsolutions.plataforma.pedido;

import com.techsolutions.plataforma.modelo.Dinero;
import java.math.BigDecimal;

/** Línea inmutable de un pedido. El precio unitario queda fijado al crear el pedido. */
public record LineaPedido(String codigoProducto, String nombreProducto, int cantidad,
                          BigDecimal precioUnitario, BigDecimal costoUnitario) {
    public LineaPedido {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
    }
    public BigDecimal subtotal() { return Dinero.redondear(precioUnitario.multiply(BigDecimal.valueOf(cantidad))); }
    public BigDecimal costoTotal() { return Dinero.redondear(costoUnitario.multiply(BigDecimal.valueOf(cantidad))); }
}
