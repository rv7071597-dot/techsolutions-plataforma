package com.techsolutions.plataforma.pago;

import com.techsolutions.plataforma.modelo.Dinero;
import com.techsolutions.plataforma.pago.externo.YapeApi;
import java.math.BigDecimal;
import java.util.Map;

/** PATRÓN ADAPTER – Adapter. Convierte soles a céntimos y el mapa de respuesta de Yape a ResultadoPago. */
public class YapeAdapter implements PasarelaPago {
    private final YapeApi api;

    public YapeAdapter(YapeApi api) { this.api = api; }

    @Override public String codigo() { return "YAPE"; }
    @Override public String nombre() { return "Yape"; }

    @Override
    public ResultadoPago pagar(SolicitudPago s) {
        int centimos = s.montoSoles().multiply(BigDecimal.valueOf(100)).intValueExact();
        Map<String, Object> r = api.enviarCobro(s.cuenta(), centimos, s.concepto());
        boolean ok = "OK".equals(r.get("estado"));
        return new ResultadoPago(ok, codigo(), (String) r.get("idOperacion"), Dinero.redondear(s.montoSoles()), "PEN",
                ok ? "Cobro Yape confirmado" : "Yape rechazó el cobro: " + r.get("motivo"));
    }
}
