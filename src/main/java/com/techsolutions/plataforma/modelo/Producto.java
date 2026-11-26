package com.techsolutions.plataforma.modelo;

import java.math.BigDecimal;
import java.util.Objects;

/** Producto del catálogo. Es el experto en su propio stock (GRASP Experto en información). */
public class Producto {
    private final String codigo;
    private final String nombre;
    private final String categoria;
    private final BigDecimal precioBase;
    private final BigDecimal costo;
    private int stock;
    private int stockMinimo;

    public Producto(String codigo, String nombre, String categoria, BigDecimal precioBase,
                    BigDecimal costo, int stock, int stockMinimo) {
        if (codigo == null || codigo.isBlank()) throw new IllegalArgumentException("El código es obligatorio");
        if (precioBase == null || precioBase.signum() <= 0) throw new IllegalArgumentException("El precio debe ser mayor a 0");
        if (stock < 0 || stockMinimo < 0) throw new IllegalArgumentException("Stock y stock mínimo no pueden ser negativos");
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = Objects.requireNonNull(nombre);
        this.categoria = Objects.requireNonNull(categoria).trim().toUpperCase();
        this.precioBase = Dinero.redondear(precioBase);
        this.costo = Dinero.redondear(costo);
        this.stock = stock;
        this.stockMinimo = stockMinimo;
    }

    public boolean estaBajoMinimo() { return stock < stockMinimo; }

    public boolean hayStockPara(int cantidad) { return cantidad > 0 && stock >= cantidad; }

    /**
     * Cambia el stock. Se invoca únicamente desde {@code Inventario}, que es el sujeto
     * del patrón Observer: así cada cambio de stock puede notificar a los observadores.
     */
    public void ajustarStock(int delta) {
        if (stock + delta < 0) throw new IllegalStateException("Stock insuficiente de " + codigo + ": disponible " + stock);
        stock += delta;
    }

    /** RF6: el stock mínimo es configurable por producto (se invoca desde Inventario). */
    public void fijarStockMinimo(int minimo) {
        if (minimo < 0) throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        this.stockMinimo = minimo;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecioBase() { return precioBase; }
    public BigDecimal getCosto() { return costo; }
    public int getStock() { return stock; }
    public int getStockMinimo() { return stockMinimo; }
}
