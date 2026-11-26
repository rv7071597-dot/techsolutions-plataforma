package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.modelo.Rol;
import com.techsolutions.plataforma.precio.CalculadoraPrecios;
import com.techsolutions.plataforma.precio.PrecioDescuentoPorcentual;
import com.techsolutions.plataforma.seguridad.ServicioAutenticacion;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** RF9/RF10: consultar y cambiar la estrategia de precios vigente. */
@RestController
@RequestMapping("/api/precios")
public class PrecioController {
    private final CalculadoraPrecios precios;
    private final ServicioAutenticacion auth;

    public PrecioController(CalculadoraPrecios precios, ServicioAutenticacion auth) {
        this.precios = precios;
        this.auth = auth;
    }

    @GetMapping
    public Map<String, Object> estado() {
        return Map.of(
                "actual", precios.getActual().codigo(),
                "descripcionActual", precios.getActual().descripcion(),
                "porcentajeDescuento", precios.obtener("DESCUENTO", PrecioDescuentoPorcentual.class).getPorcentaje(),
                "estrategias", precios.disponibles().stream()
                        .map(e -> Map.of("codigo", e.codigo(), "descripcion", e.descripcion())).toList());
    }

    @PutMapping("/estrategia")
    public Map<String, Object> cambiar(@RequestBody Dtos.EstrategiaRequest r,
                                       @RequestHeader(value = "X-Usuario", required = false) String u,
                                       @RequestHeader(value = "X-Clave", required = false) String c) {
        auth.exigirRol(new Credenciales(u, c), Rol.ADMIN);
        if (r.porcentaje() != null) precios.obtener("DESCUENTO", PrecioDescuentoPorcentual.class).setPorcentaje(r.porcentaje());
        precios.cambiarEstrategia(r.codigo());
        return estado();
    }
}
