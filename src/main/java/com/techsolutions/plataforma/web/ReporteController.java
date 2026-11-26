package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.reporte.ReporteFinanciero;
import com.techsolutions.plataforma.reporte.ServicioReportes;
import java.time.YearMonth;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * RF3/RF4: el controlador depende de la interfaz ServicioReportes; Spring le inyecta el PROXY,
 * así nunca accede directamente al servicio real.
 */
@RestController
public class ReporteController {
    private final ServicioReportes reportes;

    public ReporteController(ServicioReportes reportes) { this.reportes = reportes; }

    @GetMapping("/api/reportes")
    public ReporteFinanciero generar(@RequestParam(required = false) String periodo,
                                     @RequestHeader(value = "X-Usuario", required = false) String u,
                                     @RequestHeader(value = "X-Clave", required = false) String c) {
        String p = periodo == null || periodo.isBlank() ? YearMonth.now().toString() : periodo;
        return reportes.generar(new Credenciales(u, c), p);
    }
}
