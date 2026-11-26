package com.techsolutions.plataforma.pedido.estado;

/**
 * PATRÓN STATE – State. El pedido delega en su estado qué operaciones están permitidas:
 * el mismo pedido se comporta distinto según su estado interno (sin if/switch sobre el estado).
 * Cada operación devuelve el siguiente estado o lanza una excepción si no está permitida.
 */
public interface EstadoPedido {
    String nombre();
    EstadoPedido procesar();
    EstadoPedido cancelar();
    EstadoPedido pagar();
    /** Lanza excepción si el pedido ya no admite cambios de descuento o líneas. */
    void validarModificacion();
    /** Indica si en este estado las unidades del pedido ya fueron descontadas del inventario. */
    boolean stockDescontado();
    /** Indica si se puede volver a una versión anterior desde este estado (un pedido pagado no). */
    boolean permiteRestaurar();

    /** Recupera el estado a partir de su nombre (se usa al restaurar un memento). */
    static EstadoPedido desdeNombre(String nombre) {
        EstadoPedido e = java.util.Map.<String, EstadoPedido>of(
                "PENDIENTE", EstadoPendiente.INSTANCIA,
                "PROCESADO", EstadoProcesado.INSTANCIA,
                "PAGADO", EstadoPagado.INSTANCIA,
                "CANCELADO", EstadoCancelado.INSTANCIA).get(nombre);
        if (e == null) throw new IllegalArgumentException("Estado desconocido: " + nombre);
        return e;
    }
}
