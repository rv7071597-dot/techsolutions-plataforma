package com.techsolutions.plataforma.pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PATRÓN MEMENTO – Caretaker. Guarda las versiones (mementos) de cada pedido
 * sin conocer ni modificar su contenido (RF8).
 */
public class HistorialVersiones {
    private final Map<String, List<PedidoMemento>> versiones = new ConcurrentHashMap<>();

    public void guardar(String pedidoId, PedidoMemento m) {
        versiones.computeIfAbsent(pedidoId, k -> new ArrayList<>()).add(m);
    }

    /** Devuelve la versión indicada (empieza en 1). */
    public PedidoMemento obtener(String pedidoId, int version) {
        List<PedidoMemento> lista = versiones.getOrDefault(pedidoId, List.of());
        if (version < 1 || version > lista.size())
            throw new IllegalArgumentException("El pedido " + pedidoId + " no tiene la versión " + version);
        return lista.get(version - 1);
    }

    public List<PedidoMemento> listar(String pedidoId) { return List.copyOf(versiones.getOrDefault(pedidoId, List.of())); }

    public void eliminar(String pedidoId) { versiones.remove(pedidoId); }
}
