package com.techsolutions.plataforma.precio;

import com.techsolutions.plataforma.modelo.Producto;
import java.math.BigDecimal;

/** PATRÓN STRATEGY – ConcreteStrategy: precio de lista. */
public class PrecioEstandar implements EstrategiaPrecio {
    @Override public String codigo() { return "ESTANDAR"; }
    @Override public String descripcion() { return "Precio estándar (precio de lista)"; }
    @Override public BigDecimal precioUnitario(Producto p) { return p.getPrecioBase(); }
}
