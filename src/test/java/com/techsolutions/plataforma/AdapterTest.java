package com.techsolutions.plataforma;

import static org.junit.jupiter.api.Assertions.*;

import com.techsolutions.plataforma.pago.*;
import com.techsolutions.plataforma.pago.externo.PayPalSdk;
import com.techsolutions.plataforma.pago.externo.PlinClient;
import com.techsolutions.plataforma.pago.externo.YapeApi;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF1 y RF2 – Patrón Adapter. */
class AdapterTest {
    private Fixture f;
    private GestorPasarelas gestor;
    private ServicioPagos pagos;

    @BeforeEach
    void preparar() {
        f = new Fixture();
        gestor = new GestorPasarelas(List.of(new PayPalAdapter(new PayPalSdk()), new YapeAdapter(new YapeApi()), new PlinAdapter(new PlinClient())));
        pagos = new ServicioPagos(gestor, f.pedidos, f.versiones);
    }

    private String pedidoProcesado(String codigo, int cantidad) {
        String id = f.controlador.crear("Cliente", Fixture.items(codigo, cantidad), "vendedor").getId();
        f.controlador.procesar(id, "vendedor");
        return id;
    }

    @Test
    void yapeCobraEnCentimosATravesDeLaInterfazComun() {
        PasarelaPago yape = gestor.obtener("YAPE");
        ResultadoPago r = yape.pagar(new SolicitudPago("P-1", new BigDecimal("59.90"), "987654321", "prueba"));
        assertTrue(r.exitoso());
        assertEquals("PEN", r.moneda());
        assertTrue(r.codigoOperacion().startsWith("YP"));
    }

    @Test
    void payPalConvierteSolesADolares() {
        ResultadoPago r = gestor.obtener("PAYPAL").pagar(new SolicitudPago("P-1", new BigDecimal("100.00"), "cliente@correo.pe", "prueba"));
        assertTrue(r.exitoso());
        assertEquals(new BigDecimal("27.00"), r.montoCobrado());
        assertEquals("USD", r.moneda());
    }

    @Test
    void plinRechazaMontosSobreSuLimiteConMensajeUniforme() {
        ResultadoPago r = gestor.obtener("PLIN").pagar(new SolicitudPago("P-1", new BigDecimal("800.00"), "987654321", "prueba"));
        assertFalse(r.exitoso());
        assertTrue(r.mensaje().contains("límite"));
    }

    @Test
    void servicioDePagosPagaElPedidoYCambiaSuEstado() {
        String id = pedidoProcesado("ACC-200", 2);
        ResultadoPago r = pagos.pagar(id, "yape", "987654321");
        assertTrue(r.exitoso());
        assertEquals("PAGADO", f.pedidos.obtener(id).getEstado().nombre());
        assertEquals("Yape", f.pedidos.obtener(id).getPasarelaPago());
    }

    @Test
    void pasarelaDeshabilitadaNoSePuedeUsar() {
        gestor.habilitar("PLIN", false);
        String id = pedidoProcesado("ACC-200", 1);
        assertThrows(IllegalStateException.class, () -> pagos.pagar(id, "PLIN", "987654321"));
        gestor.habilitar("PLIN", true);
        assertTrue(pagos.pagar(id, "PLIN", "987654321").exitoso());
    }

    @Test
    void nuevaPasarelaSeIntegraSinModificarElCliente() {
        PasarelaPago tarjeta = new PasarelaPago() {
            public String codigo() { return "TARJETA"; }
            public String nombre() { return "Tarjeta Niubiz"; }
            public ResultadoPago pagar(SolicitudPago s) { return new ResultadoPago(true, "TARJETA", "NB-1", s.montoSoles(), "PEN", "OK"); }
        };
        gestor.registrar(tarjeta);
        String id = pedidoProcesado("NET-500", 1);
        assertTrue(pagos.pagar(id, "TARJETA", "4111").exitoso());
    }
}
