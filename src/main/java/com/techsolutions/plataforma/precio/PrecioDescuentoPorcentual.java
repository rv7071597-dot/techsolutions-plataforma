package com.techsolutions.plataforma.precio;

import com.techsolutions.plataforma.modelo.Dinero;
import com.techsolutions.plataforma.modelo.Producto;
import java.math.BigDecimal;

/** PATRÓN STRATEGY – ConcreteStrategy: descuento porcentual sobre el precio de lista (promociones). */
public class PrecioDescuentoPorcentual implements EstrategiaPrecio {
    private volatile BigDecimal porcentaje;

    public PrecioDescuentoPorcentual(BigDecimal porcentaje) { setPorcentaje(porcentaje); }

    public void setPorcentaje(BigDecimal porcentaje) {
        if (porcentaje == null || porcentaje.signum() <= 0 || porcentaje.compareTo(new BigDecimal("90")) > 0)
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 90");
        this.porcentaje = porcentaje;
    }

    public BigDecimal getPorcentaje() { return porcentaje; }

    @Override public String codigo() { return "DESCUENTO"; }
    @Override public String descripcion() { return "Descuento porcentual (" + porcentaje.stripTrailingZeros().toPlainString() + " %)"; }

    @Override
    public BigDecimal precioUnitario(Producto p) {
        BigDecimal factor = BigDecimal.ONE.subtract(porcentaje.divide(BigDecimal.valueOf(100)));
        return Dinero.redondear(p.getPrecioBase().multiply(factor));
    }
}
