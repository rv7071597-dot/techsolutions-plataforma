package com.techsolutions.plataforma;

import static org.junit.jupiter.api.Assertions.*;

import com.techsolutions.plataforma.inventario.EventoStock;
import com.techsolutions.plataforma.inventario.ObservadorStock;
import com.techsolutions.plataforma.modelo.Rol;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF5 y RF6 – Patrón Observer. */
class ObserverTest {
    private Fixture f;

    @BeforeEach
    void preparar() { f = new Fixture(); }

    @Test
    void notificaAGerenteYComprasCuandoElStockCaeBajoElMinimo() {
        f.inventario.descontar("SMP-300", 3);            // 10 → 7, mínimo 8
        assertEquals(1, f.centro.para(Rol.GERENTE).size());
        assertEquals(1, f.centro.para(Rol.COMPRAS).size());
        assertEquals(0, f.centro.para(Rol.VENDEDOR).size());
        assertTrue(f.centro.para(Rol.GERENTE).get(0).mensaje().contains("SMP-300"));
        assertEquals(1, f.auditoria.getRegistros().size());
    }

    @Test
    void noNotificaMientrasElStockSigaSobreElMinimoNiRepiteLaAlerta() {
        f.inventario.descontar("SMP-300", 2);            // 10 → 8 (no está por debajo)
        assertTrue(f.centro.todas().isEmpty());
        f.inventario.descontar("SMP-300", 1);            // 8 → 7: alerta
        f.inventario.descontar("SMP-300", 1);            // 7 → 6: ya estaba bajo, no se repite
        assertEquals(2, f.centro.todas().size());        // una para Gerente y una para Compras
    }

    @Test
    void elStockMinimoEsConfigurablePorProducto() {
        f.inventario.configurarStockMinimo("LAP-100", 12); // stock 10 < 12 → alerta inmediata
        assertEquals(12, f.productos.obtener("LAP-100").getStockMinimo());
        assertEquals(5, f.productos.obtener("NET-500").getStockMinimo(), "los demás productos no cambian");
        assertEquals(1, f.centro.para(Rol.COMPRAS).size());
    }

    @Test
    void sePuedenAgregarYQuitarObservadoresSinCambiarElInventario() {
        List<EventoStock> recibidos = new ArrayList<>();
        ObservadorStock correo = recibidos::add;
        f.inventario.suscribir(correo);
        f.inventario.descontar("SMP-300", 3);
        assertEquals(1, recibidos.size());
        f.inventario.desuscribir(correo);
        f.inventario.reponer("SMP-300", 10);
        f.inventario.descontar("SMP-300", 12);
        assertEquals(1, recibidos.size(), "un observador desuscrito ya no recibe avisos");
    }

    @Test
    void procesarUnPedidoDisparaLaAlerta() {
        String id = f.controlador.crear("Empresa", Fixture.items("SMP-300", 3), "vendedor").getId();
        assertTrue(f.centro.todas().isEmpty(), "crear no descuenta stock");
        f.controlador.procesar(id, "vendedor");
        assertEquals(7, f.productos.obtener("SMP-300").getStock());
        assertEquals(2, f.centro.todas().size());
    }
}
