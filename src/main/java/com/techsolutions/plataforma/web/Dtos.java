package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.modelo.Producto;
import com.techsolutions.plataforma.pedido.LineaPedido;
import com.techsolutions.plataforma.pedido.Pedido;
import com.techsolutions.plataforma.pedido.PedidoMemento;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Objetos de entrada y salida de la API REST (la interfaz nunca recibe las entidades internas). */
public final class Dtos {
    private Dtos() { }

    // ---------- entrada
    public record LoginRequest(String usuario, String clave) { }
    public record ItemRequest(String codigo, int cantidad) { }
    public record CrearPedidoRequest(String cliente, List<ItemRequest> items) { }
    public record DescuentoRequest(BigDecimal porcentaje) { }
    public record RestaurarRequest(int version) { }
    public record EncolarRequest(String pedidoId, String accion, BigDecimal porcentaje) { }
    public record PagoRequest(String pedidoId, String pasarela, String cuenta) { }
    public record PasarelaRequest(boolean habilitada) { }
    public record EstrategiaRequest(String codigo, BigDecimal porcentaje) { }
    public record StockMinimoRequest(int stockMinimo) { }
    public record CantidadRequest(int cantidad) { }

    // ---------- salida
    public record ProductoDto(String codigo, String nombre, String categoria, BigDecimal precioBase, BigDecimal precioActual,
                              int stock, int stockMinimo, boolean bajoMinimo) {
        public static ProductoDto de(Producto p, BigDecimal precioActual) {
            return new ProductoDto(p.getCodigo(), p.getNombre(), p.getCategoria(), p.getPrecioBase(), precioActual,
                    p.getStock(), p.getStockMinimo(), p.estaBajoMinimo());
        }
    }

    public record PedidoDto(String id, String cliente, LocalDateTime fecha, String estado, String estrategiaPrecio,
                            List<LineaPedido> lineas, BigDecimal subtotal, BigDecimal descuentoPorcentaje,
                            BigDecimal montoDescuento, BigDecimal total, String pasarelaPago, String codigoOperacion) {
        public static PedidoDto de(Pedido p) {
            return new PedidoDto(p.getId(), p.getCliente(), p.getFecha(), p.getEstado().nombre(), p.getEstrategiaPrecio(),
                    p.getLineas(), p.subtotal(), p.getDescuentoPorcentaje(), p.montoDescuento(), p.total(),
                    p.getPasarelaPago(), p.getCodigoOperacion());
        }
    }

    public record VersionDto(int version, String descripcion, LocalDateTime fecha, String estado, BigDecimal total) {
        public static List<VersionDto> de(List<PedidoMemento> mementos) {
            return java.util.stream.IntStream.range(0, mementos.size())
                    .mapToObj(i -> new VersionDto(i + 1, mementos.get(i).getDescripcion(), mementos.get(i).getFecha(),
                            mementos.get(i).getEstado(), mementos.get(i).getTotal()))
                    .toList();
        }
    }
}
