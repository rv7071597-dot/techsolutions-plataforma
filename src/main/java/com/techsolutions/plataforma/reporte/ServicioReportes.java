package com.techsolutions.plataforma.reporte;

import com.techsolutions.plataforma.modelo.Credenciales;

/**
 * PATRÓN PROXY – Subject. El cliente pide reportes a través de esta interfaz y no sabe
 * si habla con el servicio real o con el proxy que lo protege.
 */
public interface ServicioReportes {
    ReporteFinanciero generar(Credenciales credenciales, String periodo);
}
