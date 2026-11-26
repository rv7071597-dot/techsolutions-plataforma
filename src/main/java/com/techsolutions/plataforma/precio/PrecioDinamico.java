package com.techsolutions.plataforma.precio;

import com.techsolutions.plataforma.modelo.Dinero;
import com.techsolutions.plataforma.modelo.Producto;
import java.math.BigDecimal;
import java.time.Month;
import java.util.Set;
import java.util.function.Supplier;

/**
 * PATRÓN STRATEGY – ConcreteStrategy: precio dinámico.
 * <ul>
 *   <li>Temporada alta (julio, noviembre y diciembre): +15 %.</li>
 *   <li>Demanda alta (stock escaso, ≤ 2 veces el mínimo): +10 %.</li>
 *   <li>Demanda baja (stock mayor a 5 veces el mínimo): −5 %.</li>
 * </ul>
 */
public class PrecioDinamico implements EstrategiaPrecio {
    static final Set<Month> TEMPORADA_ALTA = Set.of(Month.JULY, Month.NOVEMBER, Month.DECEMBER);
    private final Supplier<Month> mesActual;

    public PrecioDinamico(Supplier<Month> mesActual) { this.mesActual = mesActual; }

    @Override public String codigo() { return "DINAMICO"; }
    @Override public String descripcion() { return "Precio dinámico (temporada y demanda)"; }

    @Override
    public BigDecimal precioUnitario(Producto p) {
        BigDecimal factor = BigDecimal.ONE
                .add(TEMPORADA_ALTA.contains(mesActual.get()) ? new BigDecimal("0.15") : BigDecimal.ZERO)
                .add(ajustePorDemanda(p));
        return Dinero.redondear(p.getPrecioBase().multiply(factor));
    }

    private BigDecimal ajustePorDemanda(Producto p) {
        int minimo = Math.max(1, p.getStockMinimo());
        if (p.getStock() <= minimo * 2) return new BigDecimal("0.10");
        if (p.getStock() > minimo * 5) return new BigDecimal("-0.05");
        return BigDecimal.ZERO;
    }
}
