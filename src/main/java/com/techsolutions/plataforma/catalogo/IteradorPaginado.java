package com.techsolutions.plataforma.catalogo;

import com.techsolutions.plataforma.modelo.Producto;
import java.util.NoSuchElementException;

/**
 * PATRÓN ITERATOR – ConcreteIterator. Envuelve otro iterador y entrega solo una página:
 * salta (pagina − 1) × tamaño elementos y luego entrega como máximo "tamaño" elementos.
 */
class IteradorPaginado implements Iterador<Producto> {
    private final Iterador<Producto> base;
    private int restantes;

    IteradorPaginado(Iterador<Producto> base, int pagina, int tamanio) {
        if (pagina < 1 || tamanio < 1 || tamanio > 100) throw new IllegalArgumentException("Página desde 1 y tamaño entre 1 y 100");
        this.base = base;
        this.restantes = tamanio;
        for (int i = 0; i < (pagina - 1) * tamanio && base.tieneSiguiente(); i++) base.siguiente();
    }

    @Override public boolean tieneSiguiente() { return restantes > 0 && base.tieneSiguiente(); }

    @Override
    public Producto siguiente() {
        if (!tieneSiguiente()) throw new NoSuchElementException("Fin de la página");
        restantes--;
        return base.siguiente();
    }
}
