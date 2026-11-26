package com.techsolutions.plataforma.precio;

import com.techsolutions.plataforma.modelo.Producto;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PATRÓN STRATEGY – Context. Usa la estrategia vigente sin saber cuál es (polimorfismo).
 * RF10: el administrador cambia la estrategia en tiempo de ejecución por su código.
 */
public class CalculadoraPrecios {
    private final Map<String, EstrategiaPrecio> estrategias = new LinkedHashMap<>();
    private volatile EstrategiaPrecio actual;

    public CalculadoraPrecios(Collection<? extends EstrategiaPrecio> disponibles, String codigoInicial) {
        disponibles.forEach(e -> estrategias.put(e.codigo(), e));
        cambiarEstrategia(codigoInicial);
    }

    public void cambiarEstrategia(String codigo) {
        EstrategiaPrecio e = codigo == null ? null : estrategias.get(codigo.trim().toUpperCase());
        if (e == null) throw new IllegalArgumentException("Estrategia de precio desconocida: " + codigo);
        this.actual = e;
    }

    public BigDecimal precioPara(Producto p) { return actual.precioUnitario(p); }

    public EstrategiaPrecio getActual() { return actual; }

    public <T extends EstrategiaPrecio> T obtener(String codigo, Class<T> tipo) { return tipo.cast(estrategias.get(codigo)); }

    public List<EstrategiaPrecio> disponibles() { return List.copyOf(estrategias.values()); }
}
