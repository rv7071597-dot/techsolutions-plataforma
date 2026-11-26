package com.techsolutions.plataforma.pedido.estado;

/** PATRÓN STATE – ConcreteState: pedido recién creado; admite descuentos, procesarse o cancelarse. */
public final class EstadoPendiente implements EstadoPedido {
    public static final EstadoPendiente INSTANCIA = new EstadoPendiente();
    private EstadoPendiente() { }

    @Override public String nombre() { return "PENDIENTE"; }
    @Override public EstadoPedido procesar() { return EstadoProcesado.INSTANCIA; }
    @Override public EstadoPedido cancelar() { return EstadoCancelado.INSTANCIA; }
    @Override public EstadoPedido pagar() { throw new IllegalStateException("El pedido debe procesarse antes de pagarse"); }
    @Override public void validarModificacion() { /* permitido */ }
    @Override public boolean stockDescontado() { return false; }
    @Override public boolean permiteRestaurar() { return true; }
}
