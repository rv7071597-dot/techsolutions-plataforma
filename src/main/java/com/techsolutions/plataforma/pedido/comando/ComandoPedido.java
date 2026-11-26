package com.techsolutions.plataforma.pedido.comando;

/**
 * PATRÓN COMMAND – Command. Cada acción sobre un pedido (crear, procesar, aplicar descuento,
 * cancelar) es un objeto que se puede ejecutar, deshacer, encolar y registrar en un historial (RF7).
 */
public interface ComandoPedido {
    void ejecutar();
    void deshacer();
    String descripcion();
    String pedidoId();
}
