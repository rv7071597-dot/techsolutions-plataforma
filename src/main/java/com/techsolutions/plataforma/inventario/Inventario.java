package com.techsolutions.plataforma.inventario;

import com.techsolutions.plataforma.modelo.Producto;
import com.techsolutions.plataforma.pedido.LineaPedido;
import com.techsolutions.plataforma.repositorio.ProductoRepositorio;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * PATRÓN OBSERVER – Subject (sujeto concreto).
 * Es el único punto que modifica el stock. Cuando un producto pasa a estar por debajo de su
 * mínimo, notifica a todos los observadores suscritos (relación uno a muchos) – RF5.
 */
public class Inventario {
    private final ProductoRepositorio productos;
    private final List<ObservadorStock> observadores = new CopyOnWriteArrayList<>();

    public Inventario(ProductoRepositorio productos) { this.productos = productos; }

    public void suscribir(ObservadorStock o) { observadores.add(o); }
    public void desuscribir(ObservadorStock o) { observadores.remove(o); }
    public int cantidadObservadores() { return observadores.size(); }

    public synchronized void descontar(String codigo, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        cambiarStock(productos.obtener(codigo), -cantidad);
    }

    public synchronized void reponer(String codigo, int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        cambiarStock(productos.obtener(codigo), cantidad);
    }

    /** Descuenta todas las líneas o ninguna: primero valida y luego aplica. */
    public synchronized void descontarLineas(List<LineaPedido> lineas) {
        for (LineaPedido l : lineas) {
            Producto p = productos.obtener(l.codigoProducto());
            if (!p.hayStockPara(l.cantidad()))
                throw new IllegalStateException("Stock insuficiente de " + p.getCodigo() + ": disponible " + p.getStock());
        }
        lineas.forEach(l -> cambiarStock(productos.obtener(l.codigoProducto()), -l.cantidad()));
    }

    public synchronized void reponerLineas(List<LineaPedido> lineas) {
        lineas.forEach(l -> cambiarStock(productos.obtener(l.codigoProducto()), l.cantidad()));
    }

    /** RF6: el nivel mínimo es configurable por producto. Si el stock ya está por debajo, se alerta. */
    public synchronized void configurarStockMinimo(String codigo, int minimo) {
        Producto p = productos.obtener(codigo);
        boolean antes = p.estaBajoMinimo();
        p.fijarStockMinimo(minimo);
        if (!antes && p.estaBajoMinimo()) notificar(p);
    }

    private void cambiarStock(Producto p, int delta) {
        boolean estabaBajo = p.estaBajoMinimo();
        p.ajustarStock(delta);
        if (!estabaBajo && p.estaBajoMinimo()) notificar(p);   // solo al cruzar el umbral
    }

    private void notificar(Producto p) {
        EventoStock e = new EventoStock(p.getCodigo(), p.getNombre(), p.getStock(), p.getStockMinimo(), LocalDateTime.now());
        observadores.forEach(o -> o.stockBajo(e));
    }
}
