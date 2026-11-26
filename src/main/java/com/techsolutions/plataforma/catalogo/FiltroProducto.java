package com.techsolutions.plataforma.catalogo;

import com.techsolutions.plataforma.modelo.Producto;
import java.math.BigDecimal;

/** Criterios de búsqueda del catálogo (RF11). Todos son opcionales. */
public record FiltroProducto(String texto, String categoria, BigDecimal precioMaximo, boolean soloConStock) {

    public static FiltroProducto ninguno() { return new FiltroProducto(null, null, null, false); }

    public boolean acepta(Producto p) {
        return (texto == null || texto.isBlank()
                    || p.getNombre().toLowerCase().contains(texto.trim().toLowerCase())
                    || p.getCodigo().toLowerCase().contains(texto.trim().toLowerCase()))
                && (categoria == null || categoria.isBlank() || p.getCategoria().equalsIgnoreCase(categoria.trim()))
                && (precioMaximo == null || p.getPrecioBase().compareTo(precioMaximo) <= 0)
                && (!soloConStock || p.getStock() > 0);
    }
}
