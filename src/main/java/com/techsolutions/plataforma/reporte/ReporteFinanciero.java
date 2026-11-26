package com.techsolutions.plataforma.reporte;

import com.techsolutions.plataforma.modelo.NivelAcceso;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Reporte financiero de un periodo (AAAA-MM). El nivel COMPLETO incluye costos, margen y detalle;
 * el nivel RESUMEN solo incluye las ventas totales (RF4).
 */
public record ReporteFinanciero(String periodo, NivelAcceso nivel, LocalDateTime generadoEn, boolean desdeCache,
                                int pedidosPagados, BigDecimal ventasTotales, BigDecimal costoVentas, BigDecimal margenBruto,
                                Map<String, BigDecimal> ventasPorPasarela, Map<String, Integer> pedidosPorEstado,
                                List<Map<String, Object>> detalle) {

    /** Versión recortada para roles sin acceso completo. */
    public ReporteFinanciero comoResumen() {
        return new ReporteFinanciero(periodo, NivelAcceso.RESUMEN, generadoEn, desdeCache, pedidosPagados, ventasTotales,
                null, null, Map.of(), Map.of(), List.of());
    }

    public ReporteFinanciero marcadoDesdeCache() {
        return new ReporteFinanciero(periodo, nivel, generadoEn, true, pedidosPagados, ventasTotales, costoVentas, margenBruto,
                ventasPorPasarela, pedidosPorEstado, detalle);
    }
}
