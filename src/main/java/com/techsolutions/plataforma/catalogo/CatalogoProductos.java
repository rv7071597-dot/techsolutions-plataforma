package com.techsolutions.plataforma.catalogo;

import com.techsolutions.plataforma.modelo.Producto;
import com.techsolutions.plataforma.repositorio.ProductoRepositorio;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

/**
 * PATRÓN ITERATOR – ConcreteAggregate. El catálogo nunca entrega su colección interna (RF12):
 * solo ofrece iteradores (ordenados por nombre, filtrados y paginados).
 */
public class CatalogoProductos implements ColeccionProductos {
    private final ProductoRepositorio repositorio;

    public CatalogoProductos(ProductoRepositorio repositorio) { this.repositorio = repositorio; }

    @Override
    public Iterador<Producto> crearIterador(FiltroProducto filtro) {
        Producto[] ordenados = repositorio.todos().stream()
                .sorted(Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toArray(Producto[]::new);
        return new IteradorCatalogo(ordenados, filtro == null ? FiltroProducto.ninguno() : filtro);
    }

    public Iterador<Producto> crearIteradorPaginado(FiltroProducto filtro, int pagina, int tamanio) {
        return new IteradorPaginado(crearIterador(filtro), pagina, tamanio);
    }

    /** Arma una página de resultados recorriendo el catálogo solo con iteradores. */
    public PaginaProductos pagina(FiltroProducto filtro, int pagina, int tamanio) {
        Iterador<Producto> it = crearIteradorPaginado(filtro, pagina, tamanio);
        java.util.List<Producto> items = new java.util.ArrayList<>();
        while (it.tieneSiguiente()) items.add(it.siguiente());
        int total = contar(filtro);
        int paginas = Math.max(1, (int) Math.ceil(total / (double) tamanio));
        return new PaginaProductos(items, pagina, tamanio, total, paginas);
    }

    public int contar(FiltroProducto filtro) {
        int n = 0;
        for (Iterador<Producto> it = crearIterador(filtro); it.tieneSiguiente(); it.siguiente()) n++;
        return n;
    }

    public Set<String> categorias() {
        Set<String> cats = new TreeSet<>();
        for (Iterador<Producto> it = crearIterador(null); it.tieneSiguiente(); ) cats.add(it.siguiente().getCategoria());
        return cats;
    }
}
