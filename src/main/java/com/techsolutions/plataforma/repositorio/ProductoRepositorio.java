package com.techsolutions.plataforma.repositorio;

import com.techsolutions.plataforma.modelo.Producto;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Almacenamiento en memoria de productos (GRASP Fabricación pura). */
public class ProductoRepositorio {
    private final Map<String, Producto> productos = new ConcurrentHashMap<>();

    public void guardar(Producto p) { productos.put(p.getCodigo(), p); }

    public Optional<Producto> porCodigo(String codigo) {
        return Optional.ofNullable(codigo == null ? null : productos.get(codigo.trim().toUpperCase()));
    }

    public Producto obtener(String codigo) {
        return porCodigo(codigo).orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + codigo));
    }

    /** Vista de solo lectura; el catálogo la recorre mediante su iterador. */
    public Collection<Producto> todos() { return Collections.unmodifiableCollection(productos.values()); }
}
