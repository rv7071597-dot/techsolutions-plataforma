package com.techsolutions.plataforma.pedido.comando;

import com.techsolutions.plataforma.pedido.Pedido;

/** PATRÓN COMMAND – ConcreteCommand: procesa el pedido y descuenta el stock (puede disparar el Observer). */
public class ProcesarPedidoComando extends ComandoSobrePedido {
    public ProcesarPedidoComando(ContextoComandos ctx, String pedidoId) { super(ctx, pedidoId); }

    @Override protected void aplicar(Pedido p) { p.procesar(); }
    @Override public String descripcion() { return "Procesar pedido " + pedidoId(); }
}
