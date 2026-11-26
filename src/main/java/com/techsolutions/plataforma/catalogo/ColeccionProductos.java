package com.techsolutions.plataforma.catalogo;

import com.techsolutions.plataforma.modelo.Producto;

/** PATRÓN ITERATOR – Aggregate. Una colección que sabe crear sus propios iteradores. */
public interface ColeccionProductos {
    Iterador<Producto> crearIterador(FiltroProducto filtro);
}
