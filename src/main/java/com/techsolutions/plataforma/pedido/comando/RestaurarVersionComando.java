package com.techsolutions.plataforma.pedido.comando;

import com.techsolutions.plataforma.pedido.Pedido;

/**
 * PATRÓN COMMAND + MEMENTO: vuelve el pedido a una versión anterior guardada por el Caretaker (RF8).
 * Al ser un comando, también queda en el historial y se puede deshacer.
 */
public class RestaurarVersionComando extends ComandoSobrePedido {
    private final int version;

    public RestaurarVersionComando(ContextoComandos ctx, String pedidoId, int version) {
        super(ctx, pedidoId);
        this.version = version;
    }

    @Override protected void aplicar(Pedido p) { p.restaurar(ctx.versiones().obtener(pedidoId(), version)); }
    @Override public String descripcion() { return "Restaurar pedido " + pedidoId() + " a la versión " + version; }
}
