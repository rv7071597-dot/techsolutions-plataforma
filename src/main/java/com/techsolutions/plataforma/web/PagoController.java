package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.modelo.Rol;
import com.techsolutions.plataforma.pago.GestorPasarelas;
import com.techsolutions.plataforma.pago.ResultadoPago;
import com.techsolutions.plataforma.pago.ServicioPagos;
import com.techsolutions.plataforma.seguridad.ServicioAutenticacion;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/** RF1/RF2: pagos con cualquier pasarela adaptada y panel de habilitación. */
@RestController
public class PagoController {
    private final ServicioPagos pagos;
    private final GestorPasarelas pasarelas;
    private final ServicioAutenticacion auth;

    public PagoController(ServicioPagos pagos, GestorPasarelas pasarelas, ServicioAutenticacion auth) {
        this.pagos = pagos;
        this.pasarelas = pasarelas;
        this.auth = auth;
    }

    @GetMapping("/api/pasarelas")
    public List<Map<String, Object>> listar() { return pasarelas.estado(); }

    @PutMapping("/api/pasarelas/{codigo}")
    public List<Map<String, Object>> habilitar(@PathVariable String codigo, @RequestBody Dtos.PasarelaRequest r,
                                               @RequestHeader(value = "X-Usuario", required = false) String u,
                                               @RequestHeader(value = "X-Clave", required = false) String c) {
        auth.exigirRol(new Credenciales(u, c), Rol.ADMIN);
        pasarelas.habilitar(codigo, r.habilitada());
        return pasarelas.estado();
    }

    @PostMapping("/api/pagos")
    public ResultadoPago pagar(@RequestBody Dtos.PagoRequest r,
                               @RequestHeader(value = "X-Usuario", required = false) String u,
                               @RequestHeader(value = "X-Clave", required = false) String c) {
        auth.autenticar(new Credenciales(u, c));
        return pagos.pagar(r.pedidoId(), r.pasarela(), r.cuenta());
    }
}
