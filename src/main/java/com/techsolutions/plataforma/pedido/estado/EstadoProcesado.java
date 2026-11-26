package com.techsolutions.plataforma.pedido.estado;

/** PATRÓN STATE – ConcreteState: stock ya descontado; se puede pagar o cancelar, pero no modificar. */
public final class EstadoProcesado implements EstadoPedido {
    public static final EstadoProcesado INSTANCIA = new EstadoProcesado();
    private EstadoProcesado() { }

    @Override public String nombre() { return "PROCESADO"; }
    @Override public EstadoPedido procesar() { throw new IllegalStateException("El pedido ya fue procesado"); }
    @Override public EstadoPedido cancelar() { return EstadoCancelado.INSTANCIA; }
    @Override public EstadoPedido pagar() { return EstadoPagado.INSTANCIA; }
    @Override public void validarModificacion() { throw new IllegalStateException("Un pedido procesado ya no admite descuentos ni cambios"); }
    @Override public boolean stockDescontado() { return true; }
    @Override public boolean permiteRestaurar() { return true; }
}
