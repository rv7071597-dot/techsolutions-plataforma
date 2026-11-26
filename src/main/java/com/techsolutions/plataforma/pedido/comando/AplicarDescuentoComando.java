package com.techsolutions.plataforma.pedido.comando;

import com.techsolutions.plataforma.pedido.Pedido;
import java.math.BigDecimal;

/** PATRÓN COMMAND – ConcreteCommand: aplica un descuento porcentual al pedido. */
public class AplicarDescuentoComando extends ComandoSobrePedido {
    private final BigDecimal porcentaje;

    public AplicarDescuentoComando(ContextoComandos ctx, String pedidoId, BigDecimal porcentaje) {
        super(ctx, pedidoId);
        this.porcentaje = porcentaje;
    }

    @Override protected void aplicar(Pedido p) { p.aplicarDescuento(porcentaje); }
    @Override public String descripcion() {
        return "Aplicar descuento de " + porcentaje.stripTrailingZeros().toPlainString() + " % al pedido " + pedidoId();
    }
}
