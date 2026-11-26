package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.aplicacion.ControladorPedidos;
import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.pedido.comando.RegistroComando;
import com.techsolutions.plataforma.seguridad.ServicioAutenticacion;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Capa web de pedidos: solo traduce HTTP ↔ ControladorPedidos (GRASP Controlador).
 * RF7 (comandos e historial) y RF8 (restaurar versiones con mementos).
 */
@RestController
@RequestMapping("/api")
public class PedidoController {
    private final ControladorPedidos controlador;
    private final ServicioAutenticacion auth;

    public PedidoController(ControladorPedidos controlador, ServicioAutenticacion auth) {
        this.controlador = controlador;
        this.auth = auth;
    }

    @GetMapping("/pedidos")
    public List<Dtos.PedidoDto> listar() { return controlador.listar().stream().map(Dtos.PedidoDto::de).toList(); }

    @GetMapping("/pedidos/{id}")
    public Dtos.PedidoDto obtener(@PathVariable String id) { return Dtos.PedidoDto.de(controlador.obtener(id)); }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public Dtos.PedidoDto crear(@RequestBody Dtos.CrearPedidoRequest r,
                                @RequestHeader(value = "X-Usuario", required = false) String u,
                                @RequestHeader(value = "X-Clave", required = false) String c) {
        Map<String, Integer> items = new LinkedHashMap<>();
        if (r.items() != null) r.items().forEach(i -> items.merge(i.codigo(), i.cantidad(), Integer::sum));
        return Dtos.PedidoDto.de(controlador.crear(r.cliente(), items, usuario(u, c)));
    }

    @PostMapping("/pedidos/{id}/procesar")
    public Dtos.PedidoDto procesar(@PathVariable String id, @RequestHeader(value = "X-Usuario", required = false) String u,
                                   @RequestHeader(value = "X-Clave", required = false) String c) {
        return Dtos.PedidoDto.de(controlador.procesar(id, usuario(u, c)));
    }

    @PostMapping("/pedidos/{id}/descuento")
    public Dtos.PedidoDto descuento(@PathVariable String id, @RequestBody Dtos.DescuentoRequest r,
                                    @RequestHeader(value = "X-Usuario", required = false) String u,
                                    @RequestHeader(value = "X-Clave", required = false) String c) {
        return Dtos.PedidoDto.de(controlador.aplicarDescuento(id, r.porcentaje(), usuario(u, c)));
    }

    @PostMapping("/pedidos/{id}/cancelar")
    public Dtos.PedidoDto cancelar(@PathVariable String id, @RequestHeader(value = "X-Usuario", required = false) String u,
                                   @RequestHeader(value = "X-Clave", required = false) String c) {
        return Dtos.PedidoDto.de(controlador.cancelar(id, usuario(u, c)));
    }

    @GetMapping("/pedidos/{id}/versiones")
    public List<Dtos.VersionDto> versiones(@PathVariable String id) { return Dtos.VersionDto.de(controlador.versiones(id)); }

    @PostMapping("/pedidos/{id}/restaurar")
    public Dtos.PedidoDto restaurar(@PathVariable String id, @RequestBody Dtos.RestaurarRequest r,
                                    @RequestHeader(value = "X-Usuario", required = false) String u,
                                    @RequestHeader(value = "X-Clave", required = false) String c) {
        return Dtos.PedidoDto.de(controlador.restaurarVersion(id, r.version(), usuario(u, c)));
    }

    @PostMapping("/comandos/deshacer")
    public Map<String, String> deshacer(@RequestHeader(value = "X-Usuario", required = false) String u,
                                        @RequestHeader(value = "X-Clave", required = false) String c) {
        return Map.of("deshecho", controlador.deshacer(usuario(u, c)));
    }

    @PostMapping("/comandos/encolar")
    public Map<String, Object> encolar(@RequestBody Dtos.EncolarRequest r,
                                       @RequestHeader(value = "X-Usuario", required = false) String u,
                                       @RequestHeader(value = "X-Clave", required = false) String c) {
        controlador.encolar(r.pedidoId(), r.accion(), r.porcentaje(), usuario(u, c));
        return Map.of("enCola", controlador.enCola());
    }

    @PostMapping("/comandos/ejecutar-cola")
    public List<String> ejecutarCola(@RequestHeader(value = "X-Usuario", required = false) String u,
                                     @RequestHeader(value = "X-Clave", required = false) String c) {
        return controlador.ejecutarCola(usuario(u, c));
    }

    @GetMapping("/comandos/historial")
    public Map<String, Object> historial() {
        List<RegistroComando> h = controlador.historial();
        return Map.of("enCola", controlador.enCola(), "registros", h);
    }

    private String usuario(String u, String c) { return auth.autenticar(new Credenciales(u, c)).usuario(); }
}
