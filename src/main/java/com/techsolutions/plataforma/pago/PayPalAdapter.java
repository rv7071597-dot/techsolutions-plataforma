package com.techsolutions.plataforma.pago;

import com.techsolutions.plataforma.modelo.Dinero;
import com.techsolutions.plataforma.pago.externo.PayPalReceipt;
import com.techsolutions.plataforma.pago.externo.PayPalSdk;
import java.math.BigDecimal;

/**
 * PATRÓN ADAPTER – Adapter. Traduce la solicitud en soles al SDK de PayPal (dólares, double, recibo en inglés).
 */
public class PayPalAdapter implements PasarelaPago {
    /** Tipo de cambio referencial PEN → USD. */
    public static final BigDecimal TASA_PEN_USD = new BigDecimal("0.27");
    private final PayPalSdk sdk;

    public PayPalAdapter(PayPalSdk sdk) { this.sdk = sdk; }

    @Override public String codigo() { return "PAYPAL"; }
    @Override public String nombre() { return "PayPal"; }

    @Override
    public ResultadoPago pagar(SolicitudPago s) {
        BigDecimal dolares = Dinero.redondear(s.montoSoles().multiply(TASA_PEN_USD));
        PayPalReceipt recibo = sdk.makePayment(s.cuenta(), dolares.doubleValue(), "USD");
        return new ResultadoPago(recibo.isCompleted(), codigo(), recibo.transactionId(), dolares, "USD",
                recibo.isCompleted() ? "Pago aprobado por PayPal" : "PayPal rechazó el pago: " + recibo.detail());
    }
}
