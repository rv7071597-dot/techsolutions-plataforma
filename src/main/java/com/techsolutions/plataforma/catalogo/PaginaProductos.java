package com.techsolutions.plataforma.catalogo;

import com.techsolutions.plataforma.modelo.Producto;
import java.util.List;

/** Resultado paginado que se envía a la interfaz. */
public record PaginaProductos(List<Producto> items, int pagina, int tamanio, int totalFiltrados, int totalPaginas) { }
