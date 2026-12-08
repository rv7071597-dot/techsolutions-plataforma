package com.techsolutions.plataforma.aplicacion;

import com.techsolutions.plataforma.pedido.Pedido;
import com.techsolutions.plataforma.pedido.PedidoMemento;
import com.techsolutions.plataforma.pedido.comando.AplicarDescuentoComando;
import com.techsolutions.plataforma.pedido.comando.CancelarPedidoComando;
import com.techsolutions.plataforma.pedido.comando.ComandoPedido;
import com.techsolutions.plataforma.pedido.comando.ContextoComandos;
import com.techsolutions.plataforma.pedido.comando.CrearPedidoComando;
import com.techsolutions.plataforma.pedido.comando.GestorComandos;
import com.techsolutions.plataforma.pedido.comando.ProcesarPedidoComando;
import com.techsolutions.plataforma.pedido.comando.RegistroComando;
import com.techsolutions.plataforma.pedido.comando.RestaurarVersionComando;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * PATRÓN GRASP APLICADO: CONTROLADOR (controlador de caso de uso "Gestionar pedidos").
 * Recibe los eventos del sistema que llegan desde la interfaz (REST) y los coordina:
 * crea el comando adecuado y lo entrega al invocador (GestorComandos). La capa web no tiene lógica de negocio.
 */
public class ControladorPedidos {
    private final ContextoComandos ctx;
    private final GestorComandos gestor;

    /** Acciones que pueden encolarse, resueltas por mapa (polimorfismo, sin switch). */
    private final Map<String, BiFunction<String, BigDecimal, ComandoPedido>> acciones;

    public ControladorPedidos(ContextoComandos ctx, GestorComandos gestor) {
        this.ctx = ctx;
        this.gestor = gestor;
        this.acciones = Map.of(
                "PROCESAR", (id, pct) -> new ProcesarPedidoComando(ctx, id),
                "CANCELAR", (id, pct) -> new CancelarPedidoComando(ctx, id),
                "DESCUENTO", (id, pct) -> new AplicarDescuentoComando(ctx, id, pct));
    }

    public Pedido crear(String cliente, Map<String, Integer> items, String usuario) {
        CrearPedidoComando c = new CrearPedidoComando(ctx, cliente, items);
        gestor.ejecutar(c, usuario);
        return ctx.pedidos().obtener(c.pedidoId());
    }

    public Pedido procesar(String id, String usuario) { return ejecutar(new ProcesarPedidoComando(ctx, id), usuario); }

    public Pedido aplicarDescuento(String id, BigDecimal pct, String usuario) {
        return ejecutar(new AplicarDescuentoComando(ctx, id, pct), usuario);
    }

    public Pedido cancelar(String id, String usuario) { return ejecutar(new CancelarPedidoComando(ctx, id), usuario); }

    public Pedido restaurarVersion(String id, int version, String usuario) {
        return ejecutar(new RestaurarVersionComando(ctx, id, version), usuario);
    }

    public void encolar(String id, String accion, BigDecimal pct, String usuario) {
        BiFunction<String, BigDecimal, ComandoPedido> f = accion == null ? null : acciones.get(accion.trim().toUpperCase());
        if (f == null) throw new IllegalArgumentException("Acción no válida: " + accion + " (use PROCESAR, DESCUENTO o CANCELAR)");
        ctx.pedidos().obtener(id);
        gestor.encolar(f.apply(id.trim().toUpperCase(), pct), usuario);
    }

    public List<String> ejecutarCola(String usuario) { return gestor.ejecutarCola(usuario); }

    public String deshacer(String usuario) { return gestor.deshacer(usuario); }

    public List<RegistroComando> historial() { return gestor.historial(); }

    public int enCola() { return gestor.enCola(); }

    public List<Pedido> listar() { return ctx.pedidos().todos(); }

    public Pedido obtener(String id) { return ctx.pedidos().obtener(id); }

    public List<PedidoMemento> versiones(String id) { ctx.pedidos().obtener(id); return ctx.versiones().listar(id.trim().toUpperCase()); }

    private Pedido ejecutar(ComandoPedido c, String usuario) {
        gestor.ejecutar(c, usuario);
        return ctx.pedidos().obtener(c.pedidoId());
    }
}
