package com.techsolutions.plataforma.reporte;

import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.modelo.NivelAcceso;
import com.techsolutions.plataforma.modelo.Usuario;
import com.techsolutions.plataforma.seguridad.AccesoDenegadoException;
import com.techsolutions.plataforma.seguridad.ServicioAutenticacion;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * PATRÓN PROXY – Proxy de protección, virtual y de caché.
 * <ol>
 *   <li>Protección (RF3/RF4): valida credenciales y rol antes de llegar al servicio real.
 *       Gerente y Contador reciben el reporte completo; Compras y Vendedor solo el resumen; Administrador, nada.</li>
 *   <li>Carga perezosa: el servicio real se crea recién en la primera solicitud autorizada.</li>
 *   <li>Caché: reutiliza el reporte de un periodo mientras los datos de pedidos no cambien.</li>
 * </ol>
 */
public class ProxyServicioReportes implements ServicioReportes {
    private final ServicioAutenticacion autenticacion;
    private final Supplier<ServicioReportes> fabricaReal;
    private final LongSupplier versionDatos;
    private final Map<String, EntradaCache> cache = new ConcurrentHashMap<>();
    private volatile ServicioReportes real;
    private int aciertosCache;

    private record EntradaCache(long version, ReporteFinanciero reporte) { }

    public ProxyServicioReportes(ServicioAutenticacion autenticacion, Supplier<ServicioReportes> fabricaReal, LongSupplier versionDatos) {
        this.autenticacion = autenticacion;
        this.fabricaReal = fabricaReal;
        this.versionDatos = versionDatos;
    }

    @Override
    public ReporteFinanciero generar(Credenciales credenciales, String periodo) {
        Usuario u = autenticacion.autenticar(credenciales);                 // 401 si las credenciales fallan
        NivelAcceso nivel = u.rol().getAccesoReportes();
        if (nivel == NivelAcceso.NINGUNO)
            throw new AccesoDenegadoException("El rol " + u.rol().getEtiqueta() + " no tiene acceso a reportes financieros");

        ReporteFinanciero completo = obtenerCompleto(credenciales, periodo);
        return nivel == NivelAcceso.COMPLETO ? completo : completo.comoResumen();
    }

    private synchronized ReporteFinanciero obtenerCompleto(Credenciales c, String periodo) {
        long version = versionDatos.getAsLong();
        EntradaCache e = cache.get(periodo);
        if (e != null && e.version() == version) {
            aciertosCache++;
            return e.reporte().marcadoDesdeCache();
        }
        ReporteFinanciero nuevo = servicioReal().generar(c, periodo);
        cache.put(periodo, new EntradaCache(version, nuevo));
        return nuevo;
    }

    /** Carga perezosa del objeto real. */
    private ServicioReportes servicioReal() {
        if (real == null) real = fabricaReal.get();
        return real;
    }

    public boolean servicioRealCreado() { return real != null; }
    public synchronized int getAciertosCache() { return aciertosCache; }
}
