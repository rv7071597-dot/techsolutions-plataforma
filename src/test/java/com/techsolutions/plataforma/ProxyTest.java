package com.techsolutions.plataforma;

import static org.junit.jupiter.api.Assertions.*;

import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.modelo.NivelAcceso;
import com.techsolutions.plataforma.pago.*;
import com.techsolutions.plataforma.pago.externo.YapeApi;
import com.techsolutions.plataforma.reporte.*;
import com.techsolutions.plataforma.seguridad.AccesoDenegadoException;
import com.techsolutions.plataforma.seguridad.CredencialesInvalidasException;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF3 y RF4 – Patrón Proxy (protección, carga perezosa y caché). */
class ProxyTest {
    private Fixture f;
    private ProxyServicioReportes proxy;
    private final AtomicReference<ServicioReportesReal> real = new AtomicReference<>();
    private final String periodo = YearMonth.now().toString();

    @BeforeEach
    void preparar() {
        f = new Fixture();
        proxy = new ProxyServicioReportes(f.auth, () -> { real.set(new ServicioReportesReal(f.pedidos)); return real.get(); }, f.pedidos::version);
        ServicioPagos pagos = new ServicioPagos(new GestorPasarelas(List.of(new YapeAdapter(new YapeApi()))), f.pedidos, f.versiones);
        String id = f.controlador.crear("Ana", Fixture.items("LAP-100", 1), "vendedor").getId();
        f.controlador.procesar(id, "vendedor");
        pagos.pagar(id, "YAPE", "987654321");
    }

    @Test
    void contadorYGerenteObtienenElReporteCompleto() {
        ReporteFinanciero r = proxy.generar(new Credenciales("contador", "c1"), periodo);
        assertEquals(NivelAcceso.COMPLETO, r.nivel());
        assertEquals(1, r.pedidosPagados());
        assertNotNull(r.margenBruto());
        assertEquals(1, r.detalle().size());
        assertEquals(NivelAcceso.COMPLETO, proxy.generar(new Credenciales("gerente", "g1"), periodo).nivel());
    }

    @Test
    void vendedorSoloRecibeResumenSinCostosNiDetalle() {
        ReporteFinanciero r = proxy.generar(new Credenciales("vendedor", "v1"), periodo);
        assertEquals(NivelAcceso.RESUMEN, r.nivel());
        assertNull(r.margenBruto());
        assertTrue(r.detalle().isEmpty());
    }

    @Test
    void administradorNoTieneAccesoYCredencialesFalsasSonRechazadas() {
        assertThrows(AccesoDenegadoException.class, () -> proxy.generar(new Credenciales("admin", "a1"), periodo));
        assertThrows(CredencialesInvalidasException.class, () -> proxy.generar(new Credenciales("contador", "mala"), periodo));
        assertFalse(proxy.servicioRealCreado(), "el servicio real no debe crearse para solicitudes rechazadas");
    }

    @Test
    void elServicioRealSeCreaRecienEnLaPrimeraSolicitudAutorizada() {
        assertFalse(proxy.servicioRealCreado());
        proxy.generar(new Credenciales("gerente", "g1"), periodo);
        assertTrue(proxy.servicioRealCreado());
    }

    @Test
    void cacheReutilizaElReporteHastaQueCambianLosDatos() {
        proxy.generar(new Credenciales("gerente", "g1"), periodo);
        ReporteFinanciero segundo = proxy.generar(new Credenciales("contador", "c1"), periodo);
        assertTrue(segundo.desdeCache());
        assertEquals(1, real.get().getGeneraciones());
        f.controlador.crear("Luis", Fixture.items("ACC-200", 1), "vendedor");   // cambian los datos
        assertFalse(proxy.generar(new Credenciales("gerente", "g1"), periodo).desdeCache());
        assertEquals(2, real.get().getGeneraciones());
    }
}
