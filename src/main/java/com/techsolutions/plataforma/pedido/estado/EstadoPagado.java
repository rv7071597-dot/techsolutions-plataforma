package com.techsolutions.plataforma.pedido.estado;

/** PATRÓN STATE – ConcreteState: estado final; un pedido pagado no se cancela ni se revierte. */
public final class EstadoPagado implements EstadoPedido {
    public static final EstadoPagado INSTANCIA = new EstadoPagado();
    private EstadoPagado() { }

    @Override public String nombre() { return "PAGADO"; }
    @Override public EstadoPedido procesar() { throw new IllegalStateException("El pedido ya está pagado"); }
    @Override public EstadoPedido cancelar() { throw new IllegalStateException("Un pedido pagado no puede cancelarse"); }
    @Override public EstadoPedido pagar() { throw new IllegalStateException("El pedido ya está pagado"); }
    @Override public void validarModificacion() { throw new IllegalStateException("Un pedido pagado no admite cambios"); }
    @Override public boolean stockDescontado() { return true; }
    @Override public boolean permiteRestaurar() { return false; }
}
