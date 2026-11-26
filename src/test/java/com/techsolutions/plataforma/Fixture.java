package com.techsolutions.plataforma;

import com.techsolutions.plataforma.aplicacion.ControladorPedidos;
import com.techsolutions.plataforma.inventario.AuditoriaStock;
import com.techsolutions.plataforma.inventario.CentroNotificaciones;
import com.techsolutions.plataforma.inventario.Inventario;
import com.techsolutions.plataforma.inventario.NotificadorPorRol;
import com.techsolutions.plataforma.modelo.Producto;
import com.techsolutions.plataforma.modelo.Rol;
import com.techsolutions.plataforma.modelo.Usuario;
import com.techsolutions.plataforma.pedido.HistorialVersiones;
import com.techsolutions.plataforma.pedido.comando.ContextoComandos;
import com.techsolutions.plataforma.pedido.comando.GestorComandos;
import com.techsolutions.plataforma.precio.CalculadoraPrecios;
import com.techsolutions.plataforma.precio.PrecioDescuentoPorcentual;
import com.techsolutions.plataforma.precio.PrecioDinamico;
import com.techsolutions.plataforma.precio.PrecioEstandar;
import com.techsolutions.plataforma.repositorio.PedidoRepositorio;
import com.techsolutions.plataforma.repositorio.ProductoRepositorio;
import com.techsolutions.plataforma.seguridad.ServicioAutenticacion;
import java.math.BigDecimal;
import java.time.Month;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Arma el sistema en memoria para las pruebas (sin Spring). */
class Fixture {
    final ProductoRepositorio productos = new ProductoRepositorio();
    final PedidoRepositorio pedidos = new PedidoRepositorio();
    final HistorialVersiones versiones = new HistorialVersiones();
    final CentroNotificaciones centro = new CentroNotificaciones();
    final AuditoriaStock auditoria = new AuditoriaStock();
    final Inventario inventario = new Inventario(productos);
    final CalculadoraPrecios precios = new CalculadoraPrecios(List.of(new PrecioEstandar(),
            new PrecioDescuentoPorcentual(new BigDecimal("10")), new PrecioDinamico(() -> Month.MARCH)), "ESTANDAR");
    final GestorComandos gestor = new GestorComandos();
    final ContextoComandos ctx = new ContextoComandos(pedidos, productos, inventario, versiones, precios);
    final ControladorPedidos controlador = new ControladorPedidos(ctx, gestor);
    final ServicioAutenticacion auth = new ServicioAutenticacion(List.of(
            new Usuario("gerente", "g1", "Gerente", Rol.GERENTE),
            new Usuario("contador", "c1", "Contador", Rol.CONTADOR),
            new Usuario("compras", "p1", "Compras", Rol.COMPRAS),
            new Usuario("vendedor", "v1", "Vendedor", Rol.VENDEDOR),
            new Usuario("admin", "a1", "Admin", Rol.ADMIN)));

    Fixture() {
        inventario.suscribir(new NotificadorPorRol(Rol.GERENTE, centro));
        inventario.suscribir(new NotificadorPorRol(Rol.COMPRAS, centro));
        inventario.suscribir(auditoria);
        productos.guardar(new Producto("LAP-100", "Laptop Lenovo", "LAPTOP", new BigDecimal("2500"), new BigDecimal("1800"), 10, 3));
        productos.guardar(new Producto("SMP-300", "Smartphone Galaxy", "SMARTPHONE", new BigDecimal("1600"), new BigDecimal("1100"), 10, 8));
        productos.guardar(new Producto("ACC-200", "Mouse inalámbrico", "ACCESORIO", new BigDecimal("60"), new BigDecimal("30"), 100, 10));
        productos.guardar(new Producto("NET-500", "Router WiFi 6", "REDES", new BigDecimal("390"), new BigDecimal("260"), 15, 5));
    }

    static Map<String, Integer> items(Object... pares) {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) m.put((String) pares[i], (Integer) pares[i + 1]);
        return m;
    }
}
