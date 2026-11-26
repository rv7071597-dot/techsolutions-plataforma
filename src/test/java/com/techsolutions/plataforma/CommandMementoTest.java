package com.techsolutions.plataforma;

import static org.junit.jupiter.api.Assertions.*;

import com.techsolutions.plataforma.pedido.Pedido;
import com.techsolutions.plataforma.pedido.comando.RegistroComando;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF7 y RF8 – Patrones Command y Memento. */
class CommandMementoTest {
    private Fixture f;

    @BeforeEach
    void preparar() { f = new Fixture(); }

    @Test
    void cadaAccionQuedaRegistradaEnElHistorial() {
        String id = f.controlador.crear("Ana", Fixture.items("LAP-100", 1), "vendedor").getId();
        f.controlador.aplicarDescuento(id, new BigDecimal("10"), "vendedor");
        f.controlador.procesar(id, "vendedor");
        f.controlador.cancelar(id, "gerente");
        List<RegistroComando> h = f.controlador.historial();
        assertEquals(4, h.size());
        assertEquals("EJECUTADO", h.get(0).tipo());
        assertTrue(h.get(0).descripcion().startsWith("Cancelar pedido"));
        assertEquals("gerente", h.get(0).usuario());
    }

    @Test
    void deshacerProcesarDevuelveElPedidoAPendienteYReponeElStock() {
        String id = f.controlador.crear("Ana", Fixture.items("LAP-100", 2), "vendedor").getId();
        f.controlador.procesar(id, "vendedor");
        assertEquals(8, f.productos.obtener("LAP-100").getStock());
        f.controlador.deshacer("vendedor");
        assertEquals("PENDIENTE", f.pedidos.obtener(id).getEstado().nombre());
        assertEquals(10, f.productos.obtener("LAP-100").getStock());
    }

    @Test
    void deshacerUnDescuentoRestauraElTotalAnterior() {
        String id = f.controlador.crear("Ana", Fixture.items("ACC-200", 10), "vendedor").getId();
        BigDecimal original = f.pedidos.obtener(id).total();
        f.controlador.aplicarDescuento(id, new BigDecimal("20"), "vendedor");
        assertEquals(new BigDecimal("480.00"), f.pedidos.obtener(id).total());
        f.controlador.deshacer("vendedor");
        assertEquals(original, f.pedidos.obtener(id).total());
    }

    @Test
    void losComandosSePuedenEncolarYEjecutarDespues() {
        String id = f.controlador.crear("Ana", Fixture.items("NET-500", 1), "vendedor").getId();
        f.controlador.encolar(id, "DESCUENTO", new BigDecimal("5"), "vendedor");
        f.controlador.encolar(id, "PROCESAR", null, "vendedor");
        f.controlador.encolar(id, "DESCUENTO", new BigDecimal("5"), "vendedor");   // fallará: ya procesado
        assertEquals("PENDIENTE", f.pedidos.obtener(id).getEstado().nombre(), "encolar no ejecuta");
        assertEquals(3, f.controlador.enCola());
        List<String> r = f.controlador.ejecutarCola("vendedor");
        assertEquals(3, r.size());
        assertTrue(r.get(0).startsWith("OK"));
        assertTrue(r.get(2).startsWith("ERROR"));
        assertEquals("PROCESADO", f.pedidos.obtener(id).getEstado().nombre());
        assertEquals(0, f.controlador.enCola());
    }

    @Test
    void restaurarUnaVersionAnteriorConUnMemento() {
        String id = f.controlador.crear("Ana", Fixture.items("LAP-100", 1), "vendedor").getId();   // v1
        f.controlador.aplicarDescuento(id, new BigDecimal("10"), "vendedor");                      // v2
        f.controlador.procesar(id, "vendedor");                                                    // v3
        f.controlador.cancelar(id, "vendedor");                                                    // v4
        assertEquals(4, f.controlador.versiones(id).size());
        Pedido p = f.controlador.restaurarVersion(id, 2, "gerente");
        assertEquals("PENDIENTE", p.getEstado().nombre());
        assertEquals(new BigDecimal("10"), p.getDescuentoPorcentaje());
        assertEquals(10, f.productos.obtener("LAP-100").getStock(), "el stock queda coherente");
    }

    @Test
    void siNoHayStockAlProcesarElPedidoNoCambia() {
        String id = f.controlador.crear("Ana", Fixture.items("LAP-100", 8), "vendedor").getId();
        String otro = f.controlador.crear("Luis", Fixture.items("LAP-100", 5), "vendedor").getId();
        f.controlador.procesar(id, "vendedor");                                                    // quedan 2
        assertThrows(IllegalStateException.class, () -> f.controlador.procesar(otro, "vendedor"));
        assertEquals("PENDIENTE", f.pedidos.obtener(otro).getEstado().nombre());
        assertEquals("RECHAZADO", f.controlador.historial().get(0).tipo());
    }

    @Test
    void elMementoNoExponeElEstadoInternoDelPedido() {
        long publicos = java.util.Arrays.stream(com.techsolutions.plataforma.pedido.PedidoMemento.class.getMethods())
                .filter(m -> m.getName().equals("lineas") || m.getName().equals("descuentoPorcentaje")).count();
        assertEquals(0, publicos);
    }
}
