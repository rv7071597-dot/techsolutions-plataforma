package com.techsolutions.plataforma.config;

import com.techsolutions.plataforma.aplicacion.ControladorPedidos;
import com.techsolutions.plataforma.catalogo.CatalogoProductos;
import com.techsolutions.plataforma.inventario.AuditoriaStock;
import com.techsolutions.plataforma.inventario.CentroNotificaciones;
import com.techsolutions.plataforma.inventario.Inventario;
import com.techsolutions.plataforma.inventario.NotificadorPorRol;
import com.techsolutions.plataforma.modelo.Rol;
import com.techsolutions.plataforma.modelo.Usuario;
import com.techsolutions.plataforma.pago.GestorPasarelas;
import com.techsolutions.plataforma.pago.PasarelaPago;
import com.techsolutions.plataforma.pago.PayPalAdapter;
import com.techsolutions.plataforma.pago.PlinAdapter;
import com.techsolutions.plataforma.pago.ServicioPagos;
import com.techsolutions.plataforma.pago.YapeAdapter;
import com.techsolutions.plataforma.pago.externo.PayPalSdk;
import com.techsolutions.plataforma.pago.externo.PlinClient;
import com.techsolutions.plataforma.pago.externo.YapeApi;
import com.techsolutions.plataforma.pedido.HistorialVersiones;
import com.techsolutions.plataforma.pedido.comando.ContextoComandos;
import com.techsolutions.plataforma.pedido.comando.GestorComandos;
import com.techsolutions.plataforma.precio.CalculadoraPrecios;
import com.techsolutions.plataforma.precio.EstrategiaPrecio;
import com.techsolutions.plataforma.precio.PrecioDescuentoPorcentual;
import com.techsolutions.plataforma.precio.PrecioDinamico;
import com.techsolutions.plataforma.precio.PrecioEstandar;
import com.techsolutions.plataforma.reporte.ProxyServicioReportes;
import com.techsolutions.plataforma.reporte.ServicioReportes;
import com.techsolutions.plataforma.reporte.ServicioReportesReal;
import com.techsolutions.plataforma.repositorio.PedidoRepositorio;
import com.techsolutions.plataforma.repositorio.ProductoRepositorio;
import com.techsolutions.plataforma.seguridad.ServicioAutenticacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Ensambla los componentes. Las clases de los patrones no dependen de Spring:
 * aquí se conectan, lo que permite probarlas de forma aislada.
 */
@Configuration
public class PlataformaConfig {

    // ---------- Repositorios y servicios base
    @Bean ProductoRepositorio productoRepositorio() { return new ProductoRepositorio(); }
    @Bean PedidoRepositorio pedidoRepositorio() { return new PedidoRepositorio(); }
    @Bean HistorialVersiones historialVersiones() { return new HistorialVersiones(); }
    @Bean CentroNotificaciones centroNotificaciones() { return new CentroNotificaciones(); }
    @Bean AuditoriaStock auditoriaStock() { return new AuditoriaStock(); }

    @Bean
    ServicioAutenticacion servicioAutenticacion() {
        return new ServicioAutenticacion(List.of(
                new Usuario("gerente", "gerente123", "María Quispe", Rol.GERENTE),
                new Usuario("contador", "contador123", "Luis Ramos", Rol.CONTADOR),
                new Usuario("compras", "compras123", "Rosa Huamán", Rol.COMPRAS),
                new Usuario("vendedor", "vendedor123", "Jorge Pérez", Rol.VENDEDOR),
                new Usuario("admin", "admin123", "Administrador del sistema", Rol.ADMIN)));
    }

    // ---------- OBSERVER: sujeto + observadores suscritos
    @Bean
    Inventario inventario(ProductoRepositorio productos, CentroNotificaciones centro, AuditoriaStock auditoria) {
        Inventario inv = new Inventario(productos);
        inv.suscribir(new NotificadorPorRol(Rol.GERENTE, centro));
        inv.suscribir(new NotificadorPorRol(Rol.COMPRAS, centro));
        inv.suscribir(auditoria);
        return inv;
    }

    // ---------- STRATEGY
    @Bean EstrategiaPrecio precioEstandar() { return new PrecioEstandar(); }
    @Bean EstrategiaPrecio precioDescuento() { return new PrecioDescuentoPorcentual(new BigDecimal("10")); }
    @Bean EstrategiaPrecio precioDinamico() { return new PrecioDinamico(() -> LocalDate.now().getMonth()); }
    @Bean CalculadoraPrecios calculadoraPrecios(List<EstrategiaPrecio> estrategias) { return new CalculadoraPrecios(estrategias, "ESTANDAR"); }

    // ---------- ITERATOR
    @Bean CatalogoProductos catalogoProductos(ProductoRepositorio productos) { return new CatalogoProductos(productos); }

    // ---------- ADAPTER: cada pasarela externa se registra con su adaptador
    @Bean PasarelaPago paypal() { return new PayPalAdapter(new PayPalSdk()); }
    @Bean PasarelaPago yape() { return new YapeAdapter(new YapeApi()); }
    @Bean PasarelaPago plin() { return new PlinAdapter(new PlinClient()); }
    /** Spring inyecta TODAS las pasarelas: una pasarela nueva solo necesita su propio @Bean. */
    @Bean GestorPasarelas gestorPasarelas(List<PasarelaPago> pasarelas) { return new GestorPasarelas(pasarelas); }
    @Bean ServicioPagos servicioPagos(GestorPasarelas g, PedidoRepositorio p, HistorialVersiones v) { return new ServicioPagos(g, p, v); }

    // ---------- PROXY: el resto del sistema solo ve la interfaz ServicioReportes
    @Bean
    ServicioReportes servicioReportes(ServicioAutenticacion auth, PedidoRepositorio pedidos) {
        return new ProxyServicioReportes(auth, () -> new ServicioReportesReal(pedidos), pedidos::version);
    }

    // ---------- COMMAND + MEMENTO + GRASP Controlador
    @Bean GestorComandos gestorComandos() { return new GestorComandos(); }

    @Bean
    ContextoComandos contextoComandos(PedidoRepositorio pe, ProductoRepositorio pr, Inventario inv, HistorialVersiones hv, CalculadoraPrecios cp) {
        return new ContextoComandos(pe, pr, inv, hv, cp);
    }

    @Bean ControladorPedidos controladorPedidos(ContextoComandos ctx, GestorComandos g) { return new ControladorPedidos(ctx, g); }

    @Bean
    CommandLineRunner cargarDatosDemo(ProductoRepositorio productos, ControladorPedidos pedidos, ServicioPagos pagos) {
        return args -> DatosDemo.cargar(productos, pedidos, pagos);
    }
}
