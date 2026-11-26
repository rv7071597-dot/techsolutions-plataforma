package com.techsolutions.plataforma.catalogo;

/** PATRÓN ITERATOR – Iterator. Recorre elementos sin conocer la estructura que los guarda. */
public interface Iterador<T> {
    boolean tieneSiguiente();
    T siguiente();
}
