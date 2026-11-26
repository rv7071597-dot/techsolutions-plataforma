package com.techsolutions.plataforma.inventario;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * PATRÓN OBSERVER – ConcreteObserver. Registra cada alerta para auditoría.
 * Demuestra que se agregan observadores nuevos sin modificar el Inventario.
 */
public class AuditoriaStock implements ObservadorStock {
    private final List<String> registros = new CopyOnWriteArrayList<>();

    @Override
    public void stockBajo(EventoStock e) {
        registros.add(e.fecha() + " | " + e.codigoProducto() + " | stock " + e.stockActual() + " < mínimo " + e.stockMinimo());
    }

    public List<String> getRegistros() { return List.copyOf(registros); }
}
