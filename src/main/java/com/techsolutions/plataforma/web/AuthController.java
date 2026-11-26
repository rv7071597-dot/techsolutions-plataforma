package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.modelo.Usuario;
import com.techsolutions.plataforma.seguridad.ServicioAutenticacion;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final ServicioAutenticacion auth;

    public AuthController(ServicioAutenticacion auth) { this.auth = auth; }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Dtos.LoginRequest r) {
        Usuario u = auth.autenticar(new Credenciales(r.usuario(), r.clave()));
        return Map.of("usuario", u.usuario(), "nombre", u.nombre(), "rol", u.rol().name(), "etiqueta", u.rol().getEtiqueta());
    }

    @GetMapping("/usuarios-demo")
    public List<Map<String, String>> usuariosDemo() { return auth.usuariosDemo(); }
}
