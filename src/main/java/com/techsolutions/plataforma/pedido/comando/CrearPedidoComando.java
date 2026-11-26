package com.techsolutions.plataforma.pedido.comando;

import com.techsolutions.plataforma.modelo.Producto;
import com.techsolutions.plataforma.pedido.Pedido;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** PATRÓN COMMAND – ConcreteCommand: crea un pedido con el precio de la estrategia vigente. */
public class CrearPedidoComando implements ComandoPedido {
    private final ContextoComandos ctx;
    private final String cliente;
    private final Map<String, Integer> items;
    private String pedidoId;

    public CrearPedidoComando(ContextoComandos ctx, String cliente, Map<String, Integer> items) {
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("El pedido debe tener al menos un producto");
        this.ctx = ctx;
        this.cliente = cliente;
        this.items = new LinkedHashMap<>(items);
    }

    @Override
    public void ejecutar() {
        String id = pedidoId != null ? pedidoId : ctx.pedidos().siguienteId();
        Pedido p = new Pedido(id, cliente, LocalDateTime.now(), ctx.precios().getActual().descripcion());
        items.forEach((codigo, cantidad) -> {
            Producto prod = ctx.productos().obtener(codigo);
            if (!prod.hayStockPara(cantidad))
                throw new IllegalStateException("Stock insuficiente de " + prod.getCodigo() + ": disponible " + prod.getStock());
            p.agregarLinea(prod.getCodigo(), prod.getNombre(), cantidad, ctx.precios().precioPara(prod), prod.getCosto());
        });
        pedidoId = id;
        ctx.pedidos().guardar(p);
        ctx.versiones().guardar(id, p.crearMemento("Pedido creado"));
    }

    @Override
    public void deshacer() {
        if (pedidoId == null) throw new IllegalStateException("El comando no se ha ejecutado");
        ctx.pedidos().eliminar(pedidoId);
        ctx.versiones().eliminar(pedidoId);
    }

    @Override public String descripcion() { return "Crear pedido para " + cliente; }
    @Override public String pedidoId() { return pedidoId; }
}
