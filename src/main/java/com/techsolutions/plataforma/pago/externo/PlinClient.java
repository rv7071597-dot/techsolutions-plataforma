package com.techsolutions.plataforma.pago.externo;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * PATRÓN ADAPTER – Adaptee. Simula el cliente de Plin: transfiere soles a un celular,
 * devuelve solo true/false y el código de operación se consulta aparte.
 * Plin tiene un límite de S/ 500 por operación.
 */
public class PlinClient {
    public static final BigDecimal LIMITE_POR_OPERACION = new BigDecimal("500.00");
    private final AtomicInteger secuencia = new AtomicInteger(7000);
    private String ultimoCodigo;
    private String ultimoError;

    public boolean transferir(String numeroCelular, BigDecimal soles) {
        ultimoCodigo = null;
        if (numeroCelular == null || !numeroCelular.matches("9\\d{8}")) { ultimoError = "Número no afiliado a Plin"; return false; }
        if (soles.compareTo(LIMITE_POR_OPERACION) > 0) { ultimoError = "Supera el límite de S/ 500 por operación"; return false; }
        ultimoCodigo = "PL-" + secuencia.incrementAndGet();
        ultimoError = null;
        return true;
    }

    public String getUltimoCodigo() { return ultimoCodigo; }
    public String getUltimoError() { return ultimoError; }
}
