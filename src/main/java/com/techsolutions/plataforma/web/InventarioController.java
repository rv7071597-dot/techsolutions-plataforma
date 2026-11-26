package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.catalogo.CatalogoProductos;
import com.techsolutions.plataforma.catalogo.FiltroProducto;
import com.techsolutions.plataforma.catalogo.Iterador;
import com.techsolutions.plataforma.inventario.AuditoriaStock;
import com.techsolutions.plataforma.inventario.CentroNotificaciones;
import com.techsolutions.plataforma.inventario.Inventario;
import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.modelo.Notificacion;
import com.techsolutions.plataforma.modelo.Producto;
import com.techsolutions.plataforma.modelo.Rol;
import com.techsolutions.plataforma.precio.CalculadoraPrecios;
import com.techsolutions.plataforma.seguridad.ServicioAutenticacion;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** RF5/RF6: inventario, stock mínimo configurable y notificaciones del Observer. */
@RestController
@RequestMapping("/api")
public class InventarioController {
    private final Inventario inventario;
    private final CatalogoProductos catalogo;
    private final CalculadoraPrecios precios;
    private final CentroNotificaciones notificaciones;
    private final AuditoriaStock auditoria;
    private final ServicioAutenticacion auth;

    public InventarioController(Inventario inventario, CatalogoProductos catalogo, CalculadoraPrecios precios,
                                CentroNotificaciones notificaciones, AuditoriaStock auditoria, ServicioAutenticacion auth) {
        this.inventario = inventario;
        this.catalogo = catalogo;
        this.precios = precios;
        this.notificaciones = notificaciones;
        this.auditoria = auditoria;
        this.auth = auth;
    }

    @GetMapping("/inventario")
    public List<Dtos.ProductoDto> stock() {
        List<Dtos.ProductoDto> lista = new ArrayList<>();
        for (Iterador<Producto> it = catalogo.crearIterador(FiltroProducto.ninguno()); it.tieneSiguiente(); ) {
            Producto p = it.siguiente();
            lista.add(Dtos.ProductoDto.de(p, precios.precioPara(p)));
        }
        return lista;
    }

    @PutMapping("/inventario/{codigo}/stock-minimo")
    public void stockMinimo(@PathVariable String codigo, @RequestBody Dtos.StockMinimoRequest r,
                            @RequestHeader(value = "X-Usuario", required = false) String u,
                            @RequestHeader(value = "X-Clave", required = false) String c) {
        auth.exigirRol(new Credenciales(u, c), Rol.ADMIN, Rol.GERENTE, Rol.COMPRAS);
        inventario.configurarStockMinimo(codigo, r.stockMinimo());
    }

    @PostMapping("/inventario/{codigo}/reponer")
    public void reponer(@PathVariable String codigo, @RequestBody Dtos.CantidadRequest r,
                        @RequestHeader(value = "X-Usuario", required = false) String u,
                        @RequestHeader(value = "X-Clave", required = false) String c) {
        auth.exigirRol(new Credenciales(u, c), Rol.GERENTE, Rol.COMPRAS);
        inventario.reponer(codigo, r.cantidad());
    }

    @GetMapping("/notificaciones")
    public List<Notificacion> misNotificaciones(@RequestHeader(value = "X-Usuario", required = false) String u,
                                                @RequestHeader(value = "X-Clave", required = false) String c) {
        return notificaciones.para(auth.autenticar(new Credenciales(u, c)).rol());
    }

    @GetMapping("/inventario/auditoria")
    public List<String> auditoria() { return auditoria.getRegistros(); }
}
