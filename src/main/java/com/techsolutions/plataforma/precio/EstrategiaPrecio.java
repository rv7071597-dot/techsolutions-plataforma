package com.techsolutions.plataforma.precio;

import com.techsolutions.plataforma.modelo.Producto;
import java.math.BigDecimal;

/** PATRÓN STRATEGY – Strategy. Familia de algoritmos intercambiables para calcular el precio (RF9). */
public interface EstrategiaPrecio {
    String codigo();
    String descripcion();
    BigDecimal precioUnitario(Producto producto);
}
