package com.techsolutions.plataforma;

import static org.junit.jupiter.api.Assertions.*;

import com.techsolutions.plataforma.modelo.Producto;
import com.techsolutions.plataforma.precio.*;
import java.math.BigDecimal;
import java.time.Month;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF9 y RF10 – Patrón Strategy. */
class StrategyTest {
    private Fixture f;
    private final Producto normal = new Producto("X-1", "Normal", "ACCESORIO", new BigDecimal("100"), new BigDecimal("50"), 20, 5);

    @BeforeEach
    void preparar() { f = new Fixture(); }

    @Test
    void precioEstandarYConDescuento() {
        assertEquals(new BigDecimal("100.00"), new PrecioEstandar().precioUnitario(normal));
        assertEquals(new BigDecimal("85.00"), new PrecioDescuentoPorcentual(new BigDecimal("15")).precioUnitario(normal));
    }

    @Test
    void precioDinamicoSubeEnTemporadaAltaYConStockEscaso() {
        Producto escaso = new Producto("X-2", "Escaso", "LAPTOP", new BigDecimal("100"), new BigDecimal("50"), 4, 3);
        Producto sobrante = new Producto("X-3", "Sobra", "LAPTOP", new BigDecimal("100"), new BigDecimal("50"), 60, 3);
        assertEquals(new BigDecimal("100.00"), new PrecioDinamico(() -> Month.MARCH).precioUnitario(normal));
        assertEquals(new BigDecimal("115.00"), new PrecioDinamico(() -> Month.DECEMBER).precioUnitario(normal));
        assertEquals(new BigDecimal("125.00"), new PrecioDinamico(() -> Month.NOVEMBER).precioUnitario(escaso));
        assertEquals(new BigDecimal("95.00"), new PrecioDinamico(() -> Month.MARCH).precioUnitario(sobrante));
    }

    @Test
    void elAdministradorCambiaLaEstrategiaEnTiempoDeEjecucion() {
        Producto lap = f.productos.obtener("LAP-100");
        assertEquals(new BigDecimal("2500.00"), f.precios.precioPara(lap));
        f.precios.cambiarEstrategia("descuento");
        assertEquals(new BigDecimal("2250.00"), f.precios.precioPara(lap));
        assertThrows(IllegalArgumentException.class, () -> f.precios.cambiarEstrategia("INVENTADA"));
    }

    @Test
    void elPedidoConservaElPrecioVigenteAlCrearse() {
        String id = f.controlador.crear("Ana", Fixture.items("ACC-200", 1), "vendedor").getId();
        f.precios.cambiarEstrategia("DESCUENTO");
        assertEquals(new BigDecimal("60.00"), f.pedidos.obtener(id).total());
        String otro = f.controlador.crear("Luis", Fixture.items("ACC-200", 1), "vendedor").getId();
        assertEquals(new BigDecimal("54.00"), f.pedidos.obtener(otro).total());
    }

    @Test
    void nuevasEstrategiasSeAgreganSinTocarLaCalculadora() {
        EstrategiaPrecio mayorista = new EstrategiaPrecio() {
            public String codigo() { return "MAYORISTA"; }
            public String descripcion() { return "Mayorista"; }
            public BigDecimal precioUnitario(Producto p) { return p.getCosto().multiply(new BigDecimal("1.20")); }
        };
        CalculadoraPrecios c = new CalculadoraPrecios(List.of(new PrecioEstandar(), mayorista), "MAYORISTA");
        assertEquals(0, new BigDecimal("60").compareTo(c.precioPara(normal)));
    }
}
