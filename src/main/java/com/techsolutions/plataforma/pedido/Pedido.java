package com.techsolutions.plataforma.pedido;

import com.techsolutions.plataforma.modelo.Dinero;
import com.techsolutions.plataforma.pedido.estado.EstadoPedido;
import com.techsolutions.plataforma.pedido.estado.EstadoPendiente;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido de venta.
 * <ul>
 *   <li>PATRÓN STATE – Context: delega las transiciones en {@link EstadoPedido}.</li>
 *   <li>PATRÓN MEMENTO – Originator: crea y restaura {@link PedidoMemento}.</li>
 *   <li>GRASP Experto en información: calcula su subtotal, descuento y total.</li>
 *   <li>GRASP Creador: crea sus propias líneas y sus mementos.</li>
 * </ul>
 */
public class Pedido {
    private final String id;
    private final String cliente;
    private final LocalDateTime fecha;
    private final String estrategiaPrecio;
    private List<LineaPedido> lineas = new ArrayList<>();
    private BigDecimal descuentoPorcentaje = BigDecimal.ZERO;
    private EstadoPedido estado = EstadoPendiente.INSTANCIA;
    private String pasarelaPago;
    private String codigoOperacion;

    public Pedido(String id, String cliente, LocalDateTime fecha, String estrategiaPrecio) {
        if (cliente == null || cliente.isBlank()) throw new IllegalArgumentException("El cliente es obligatorio");
        this.id = id;
        this.cliente = cliente.trim();
        this.fecha = fecha;
        this.estrategiaPrecio = estrategiaPrecio;
    }

    // ---------- GRASP Creador: el pedido crea sus líneas
    public void agregarLinea(String codigo, String nombre, int cantidad, BigDecimal precioUnitario, BigDecimal costo) {
        estado.validarModificacion();
        lineas.add(new LineaPedido(codigo, nombre, cantidad, Dinero.redondear(precioUnitario), Dinero.redondear(costo)));
    }

    // ---------- PATRÓN STATE: cada operación consulta al estado actual
    public void procesar() {
        if (lineas.isEmpty()) throw new IllegalStateException("El pedido no tiene productos");
        estado = estado.procesar();
    }

    public void cancelar() { estado = estado.cancelar(); }

    public void aplicarDescuento(BigDecimal porcentaje) {
        estado.validarModificacion();
        if (porcentaje == null || porcentaje.signum() < 0 || porcentaje.compareTo(new BigDecimal("50")) > 0)
            throw new IllegalArgumentException("El descuento debe estar entre 0 % y 50 %");
        descuentoPorcentaje = porcentaje;
    }

    /** Comprueba, sin cambiar nada, que el estado actual permite pagar. */
    public void verificarPagable() { estado.pagar(); }

    public void registrarPago(String pasarela, String codigoOperacion) {
        estado = estado.pagar();
        this.pasarelaPago = pasarela;
        this.codigoOperacion = codigoOperacion;
    }

    // ---------- GRASP Experto en información
    public BigDecimal subtotal() {
        return Dinero.redondear(lineas.stream().map(LineaPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    public BigDecimal montoDescuento() {
        return Dinero.redondear(subtotal().multiply(descuentoPorcentaje).divide(BigDecimal.valueOf(100)));
    }

    public BigDecimal total() { return Dinero.redondear(subtotal().subtract(montoDescuento())); }

    public BigDecimal costoTotal() {
        return Dinero.redondear(lineas.stream().map(LineaPedido::costoTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    // ---------- PATRÓN MEMENTO: Originator
    public PedidoMemento crearMemento(String descripcion) {
        return new PedidoMemento(descripcion, List.copyOf(lineas), descuentoPorcentaje, estado.nombre(), pasarelaPago, codigoOperacion, total());
    }

    public void restaurar(PedidoMemento m) {
        if (!estado.permiteRestaurar()) throw new IllegalStateException("Un pedido " + estado.nombre().toLowerCase() + " no puede revertirse");
        this.lineas = new ArrayList<>(m.lineas());
        this.descuentoPorcentaje = m.descuentoPorcentaje();
        this.estado = EstadoPedido.desdeNombre(m.estado());
        this.pasarelaPago = m.pasarelaPago();
        this.codigoOperacion = m.codigoOperacion();
    }

    public String getId() { return id; }
    public String getCliente() { return cliente; }
    public LocalDateTime getFecha() { return fecha; }
    public String getEstrategiaPrecio() { return estrategiaPrecio; }
    public List<LineaPedido> getLineas() { return Collections.unmodifiableList(lineas); }
    public BigDecimal getDescuentoPorcentaje() { return descuentoPorcentaje; }
    public EstadoPedido getEstado() { return estado; }
    public String getPasarelaPago() { return pasarelaPago; }
    public String getCodigoOperacion() { return codigoOperacion; }
}
