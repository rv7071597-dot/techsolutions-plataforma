package com.techsolutions.plataforma.catalogo;

import com.techsolutions.plataforma.modelo.Producto;
import java.util.NoSuchElementException;

/**
 * PATRÓN ITERATOR – ConcreteIterator. Recorre el arreglo ordenado aplicando el filtro
 * de forma perezosa: solo evalúa los productos a medida que se piden.
 */
class IteradorCatalogo implements Iterador<Producto> {
    private final Producto[] productos;
    private final FiltroProducto filtro;
    private int posicion = 0;
    private Producto siguiente;

    IteradorCatalogo(Producto[] productos, FiltroProducto filtro) {
        this.productos = productos;
        this.filtro = filtro;
        avanzar();
    }

    private void avanzar() {
        siguiente = null;
        while (posicion < productos.length && siguiente == null) {
            Producto candidato = productos[posicion++];
            if (filtro.acepta(candidato)) siguiente = candidato;
        }
    }

    @Override public boolean tieneSiguiente() { return siguiente != null; }

    @Override
    public Producto siguiente() {
        if (siguiente == null) throw new NoSuchElementException("No hay más productos");
        Producto actual = siguiente;
        avanzar();
        return actual;
    }
}
