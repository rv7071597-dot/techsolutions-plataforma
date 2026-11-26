package com.techsolutions.plataforma.seguridad;

import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.modelo.Rol;
import com.techsolutions.plataforma.modelo.Usuario;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Valida credenciales y roles (GRASP Fabricación pura: no es un concepto del dominio,
 * pero concentra la responsabilidad de seguridad en una sola clase cohesiva).
 */
public class ServicioAutenticacion {
    private final Map<String, Usuario> usuarios = new LinkedHashMap<>();

    public ServicioAutenticacion(Collection<Usuario> usuarios) {
        usuarios.forEach(u -> this.usuarios.put(u.usuario().toLowerCase(), u));
    }

    public Usuario autenticar(Credenciales c) {
        if (c == null || c.usuario() == null || c.clave() == null)
            throw new CredencialesInvalidasException("Debe enviar usuario y clave");
        Usuario u = usuarios.get(c.usuario().trim().toLowerCase());
        if (u == null || !u.clave().equals(c.clave()))
            throw new CredencialesInvalidasException("Usuario o clave incorrectos");
        return u;
    }

    /** Autentica y exige que el usuario tenga alguno de los roles indicados. */
    public Usuario exigirRol(Credenciales c, Rol... permitidos) {
        Usuario u = autenticar(c);
        if (Arrays.stream(permitidos).noneMatch(r -> r == u.rol()))
            throw new AccesoDenegadoException("El rol " + u.rol().getEtiqueta() + " no tiene permiso para esta operación");
        return u;
    }

    /** Usuarios de demostración sin claves (para la pantalla de inicio de sesión). */
    public List<Map<String, String>> usuariosDemo() {
        return usuarios.values().stream()
                .map(u -> Map.of("usuario", u.usuario(), "nombre", u.nombre(), "rol", u.rol().name()))
                .toList();
    }
}
