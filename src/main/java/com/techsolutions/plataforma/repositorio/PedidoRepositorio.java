package com.techsolutions.plataforma.repositorio;

import com.techsolutions.plataforma.pedido.Pedido;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Almacenamiento en memoria de pedidos (GRASP Fabricación pura).
 * Lleva un número de versión de los datos: el proxy de reportes lo usa para saber si su caché sigue vigente.
 */
public class PedidoRepositorio {
    private final Map<String, Pedido> pedidos = new ConcurrentHashMap<>();
    private final AtomicInteger secuencia = new AtomicInteger();
    private final AtomicLong version = new AtomicLong();

    public String siguienteId() { return String.format("P-%04d", secuencia.incrementAndGet()); }

    public void guardar(Pedido p) { pedidos.put(p.getId(), p); marcarCambio(); }

    public void eliminar(String id) { pedidos.remove(id); marcarCambio(); }

    public Pedido obtener(String id) {
        Pedido p = id == null ? null : pedidos.get(id.trim().toUpperCase());
        if (p == null) throw new IllegalArgumentException("Pedido no encontrado: " + id);
        return p;
    }

    public List<Pedido> todos() {
        return pedidos.values().stream().sorted(Comparator.comparing(Pedido::getId)).toList();
    }

    /** Se invoca cada vez que un pedido cambia, para invalidar cachés. */
    public void marcarCambio() { version.incrementAndGet(); }

    public long version() { return version.get(); }
}
