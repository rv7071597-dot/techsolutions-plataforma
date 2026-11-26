package com.techsolutions.plataforma.pago.externo;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * PATRÓN ADAPTER – Adaptee. Simula la API de Yape: cobra a un número de celular,
 * recibe el monto en CÉNTIMOS y responde con un mapa de claves en español.
 */
public class YapeApi {
    private final AtomicInteger secuencia = new AtomicInteger(5000);

    public Map<String, Object> enviarCobro(String celular, int montoEnCentimos, String glosa) {
        Map<String, Object> r = new HashMap<>();
        if (celular == null || !celular.matches("9\\d{8}")) {
            r.put("estado", "RECHAZADO");
            r.put("motivo", "Celular inválido: debe tener 9 dígitos y empezar con 9");
            return r;
        }
        r.put("estado", "OK");
        r.put("idOperacion", "YP" + secuencia.incrementAndGet());
        r.put("glosa", glosa);
        return r;
    }
}
