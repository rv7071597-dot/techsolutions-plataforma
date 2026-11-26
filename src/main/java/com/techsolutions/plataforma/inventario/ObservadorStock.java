package com.techsolutions.plataforma.inventario;

/**
 * PATRÓN OBSERVER – Observer. Cualquier componente interesado en alertas de stock bajo
 * implementa esta interfaz; el inventario no conoce las clases concretas (bajo acoplamiento).
 */
public interface ObservadorStock {
    void stockBajo(EventoStock evento);
}
