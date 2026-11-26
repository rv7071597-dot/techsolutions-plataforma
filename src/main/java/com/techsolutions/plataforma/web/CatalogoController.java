package com.techsolutions.plataforma.web;

import com.techsolutions.plataforma.catalogo.CatalogoProductos;
import com.techsolutions.plataforma.catalogo.FiltroProducto;
import com.techsolutions.plataforma.catalogo.PaginaProductos;
import com.techsolutions.plataforma.precio.CalculadoraPrecios;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** RF11/RF12: catálogo paginado y filtrado mediante iteradores. */
@RestController
@RequestMapping("/api/catalogo")
public class CatalogoController {
    private final CatalogoProductos catalogo;
    private final CalculadoraPrecios precios;

    public CatalogoController(CatalogoProductos catalogo, CalculadoraPrecios precios) {
        this.catalogo = catalogo;
        this.precios = precios;
    }

    @GetMapping
    public Map<String, Object> pagina(@RequestParam(defaultValue = "1") int pagina,
                                      @RequestParam(defaultValue = "6") int tamanio,
                                      @RequestParam(required = false) String texto,
                                      @RequestParam(required = false) String categoria,
                                      @RequestParam(required = false) BigDecimal precioMaximo,
                                      @RequestParam(defaultValue = "false") boolean soloConStock) {
        PaginaProductos p = catalogo.pagina(new FiltroProducto(texto, categoria, precioMaximo, soloConStock), pagina, tamanio);
        return Map.of(
                "items", p.items().stream().map(pr -> Dtos.ProductoDto.de(pr, precios.precioPara(pr))).toList(),
                "pagina", p.pagina(), "tamanio", p.tamanio(),
                "totalFiltrados", p.totalFiltrados(), "totalPaginas", p.totalPaginas(),
                "estrategia", precios.getActual().descripcion());
    }

    @GetMapping("/categorias")
    public Set<String> categorias() { return catalogo.categorias(); }
}
