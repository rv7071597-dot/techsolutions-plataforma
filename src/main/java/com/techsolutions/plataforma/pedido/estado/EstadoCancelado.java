package com.techsolutions.plataforma.pedido.estado;

/** PATRÓN STATE – ConcreteState: pedido anulado; solo puede recuperarse restaurando un memento. */
public final class EstadoCancelado implements EstadoPedido {
    public static final EstadoCancelado INSTANCIA = new EstadoCancelado();
    private EstadoCancelado() { }

    @Override public String nombre() { return "CANCELADO"; }
    @Override public EstadoPedido procesar() { throw new IllegalStateException("No se puede procesar un pedido cancelado"); }
    @Override public EstadoPedido cancelar() { throw new IllegalStateException("El pedido ya está cancelado"); }
    @Override public EstadoPedido pagar() { throw new IllegalStateException("No se puede pagar un pedido cancelado"); }
    @Override public void validarModificacion() { throw new IllegalStateException("Un pedido cancelado no admite cambios"); }
    @Override public boolean stockDescontado() { return false; }
    @Override public boolean permiteRestaurar() { return true; }
}
