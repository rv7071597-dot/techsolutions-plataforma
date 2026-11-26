package com.techsolutions.plataforma.pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * PATRÓN MEMENTO – Memento. Instantánea inmutable del pedido.
 * El estado interno (líneas, descuento, pago) solo es accesible desde el paquete del pedido;
 * hacia afuera (Caretaker, interfaz) solo se exponen datos descriptivos.
 */
public final class PedidoMemento {
    private final String descripcion;
    private final LocalDateTime fecha = LocalDateTime.now();
    private final List<LineaPedido> lineas;
    private final BigDecimal descuentoPorcentaje;
    private final String estado;
    private final String pasarelaPago;
    private final String codigoOperacion;
    private final BigDecimal total;

    PedidoMemento(String descripcion, List<LineaPedido> lineas, BigDecimal descuentoPorcentaje, String estado,
                  String pasarelaPago, String codigoOperacion, BigDecimal total) {
        this.descripcion = descripcion;
        this.lineas = lineas;
        this.descuentoPorcentaje = descuentoPorcentaje;
        this.estado = estado;
        this.pasarelaPago = pasarelaPago;
        this.codigoOperacion = codigoOperacion;
        this.total = total;
    }

    // Datos descriptivos (públicos)
    public String getDescripcion() { return descripcion; }
    public LocalDateTime getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public BigDecimal getTotal() { return total; }

    // Estado interno (solo para el Originator)
    List<LineaPedido> lineas() { return lineas; }
    BigDecimal descuentoPorcentaje() { return descuentoPorcentaje; }
    String estado() { return estado; }
    String pasarelaPago() { return pasarelaPago; }
    String codigoOperacion() { return codigoOperacion; }
}
