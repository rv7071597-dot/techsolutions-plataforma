package com.techsolutions.plataforma.pedido.comando;

import com.techsolutions.plataforma.pedido.Pedido;

/** PATRÓN COMMAND – ConcreteCommand: cancela el pedido (si ya estaba procesado, repone el stock). */
public class CancelarPedidoComando extends ComandoSobrePedido {
    public CancelarPedidoComando(ContextoComandos ctx, String pedidoId) { super(ctx, pedidoId); }

    @Override protected void aplicar(Pedido p) { p.cancelar(); }
    @Override public String descripcion() { return "Cancelar pedido " + pedidoId(); }
}
