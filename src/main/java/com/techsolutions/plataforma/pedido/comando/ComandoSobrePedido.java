package com.techsolutions.plataforma.pedido.comando;

import com.techsolutions.plataforma.pedido.Pedido;
import com.techsolutions.plataforma.pedido.PedidoMemento;

/**
 * Base de los comandos que actúan sobre un pedido existente.
 * Antes de ejecutar guarda un MEMENTO; deshacer restaura ese memento.
 * También mantiene el inventario coherente: si el estado pasa a "stock descontado" se descuenta
 * y si deja de estarlo se repone (la decisión la toma el ESTADO del pedido, no un if por comando).
 */
public abstract class ComandoSobrePedido implements ComandoPedido {
    protected final ContextoComandos ctx;
    private final String pedidoId;
    private PedidoMemento antes;

    protected ComandoSobrePedido(ContextoComandos ctx, String pedidoId) {
        this.ctx = ctx;
        if (pedidoId == null || pedidoId.isBlank()) throw new IllegalArgumentException("Debe indicar el pedido");
        this.pedidoId = pedidoId.trim().toUpperCase();
    }

    /** Acción concreta sobre el receptor (el pedido). */
    protected abstract void aplicar(Pedido pedido);

    @Override
    public final void ejecutar() {
        Pedido p = ctx.pedidos().obtener(pedidoId);
        antes = p.crearMemento("Antes de: " + descripcion());
        boolean descontadoAntes = p.getEstado().stockDescontado();
        aplicar(p);
        try {
            sincronizarStock(p, descontadoAntes);
        } catch (RuntimeException e) {
            p.restaurar(antes);                       // si no hay stock, se revierte el pedido
            throw e;
        }
        ctx.versiones().guardar(pedidoId, p.crearMemento(descripcion()));
        ctx.pedidos().marcarCambio();
    }

    @Override
    public final void deshacer() {
        if (antes == null) throw new IllegalStateException("El comando no se ha ejecutado");
        Pedido p = ctx.pedidos().obtener(pedidoId);
        boolean descontadoAntes = p.getEstado().stockDescontado();
        p.restaurar(antes);
        sincronizarStock(p, descontadoAntes);
        ctx.versiones().guardar(pedidoId, p.crearMemento("Deshacer: " + descripcion()));
        ctx.pedidos().marcarCambio();
    }

    private void sincronizarStock(Pedido p, boolean descontadoAntes) {
        boolean descontadoAhora = p.getEstado().stockDescontado();
        if (!descontadoAntes && descontadoAhora) ctx.inventario().descontarLineas(p.getLineas());
        if (descontadoAntes && !descontadoAhora) ctx.inventario().reponerLineas(p.getLineas());
    }

    @Override public String pedidoId() { return pedidoId; }
}
