package com.techsolutions.plataforma;

import static org.junit.jupiter.api.Assertions.*;

import com.techsolutions.plataforma.catalogo.*;
import com.techsolutions.plataforma.modelo.Producto;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF11 y RF12 – Patrón Iterator. */
class IteratorTest {
    private Fixture f;
    private CatalogoProductos catalogo;

    @BeforeEach
    void preparar() {
        f = new Fixture();
        for (int i = 1; i <= 9; i++)
            f.productos.guardar(new Producto("CAB-" + i, "Cable HDMI " + i, "ACCESORIO", new BigDecimal("20"), new BigDecimal("8"), 50, 5));
        catalogo = new CatalogoProductos(f.productos);
    }

    private List<String> nombres(Iterador<Producto> it) {
        List<String> r = new ArrayList<>();
        while (it.tieneSiguiente()) r.add(it.siguiente().getNombre());
        return r;
    }

    @Test
    void recorreElCatalogoOrdenadoPorNombre() {
        List<String> n = nombres(catalogo.crearIterador(null));
        assertEquals(13, n.size());
        List<String> ordenada = new ArrayList<>(n);
        ordenada.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(ordenada, n);
    }

    @Test
    void filtraPorCategoriaTextoYPrecio() {
        assertEquals(10, nombres(catalogo.crearIterador(new FiltroProducto(null, "accesorio", null, false))).size());
        assertEquals(List.of("Laptop Lenovo"), nombres(catalogo.crearIterador(new FiltroProducto("lenovo", null, null, false))));
        assertEquals(10, nombres(catalogo.crearIterador(new FiltroProducto(null, null, new BigDecimal("60"), false))).size());
    }

    @Test
    void paginaLosResultados() {
        PaginaProductos p1 = catalogo.pagina(new FiltroProducto(null, "ACCESORIO", null, false), 1, 4);
        PaginaProductos p3 = catalogo.pagina(new FiltroProducto(null, "ACCESORIO", null, false), 3, 4);
        assertEquals(4, p1.items().size());
        assertEquals(2, p3.items().size());
        assertEquals(10, p1.totalFiltrados());
        assertEquals(3, p1.totalPaginas());
        assertTrue(catalogo.pagina(FiltroProducto.ninguno(), 9, 4).items().isEmpty());
    }

    @Test
    void elIteradorAvisaCuandoNoHayMasElementos() {
        Iterador<Producto> it = catalogo.crearIteradorPaginado(FiltroProducto.ninguno(), 1, 1);
        it.siguiente();
        assertFalse(it.tieneSiguiente());
        assertThrows(NoSuchElementException.class, it::siguiente);
    }

    @Test
    void elCatalogoNoExponeSuColeccionInterna() {
        for (Method m : CatalogoProductos.class.getMethods())
            assertFalse(Collection.class.isAssignableFrom(m.getReturnType()) && !m.getName().equals("categorias"),
                    "no debe devolver colecciones de productos: " + m.getName());
    }
}
