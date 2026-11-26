package com.techsolutions.plataforma.pago.externo;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * PATRÓN ADAPTER – Adaptee. Simula el SDK de PayPal: cobra en dólares,
 * recibe el correo del pagador y devuelve un "recibo" con su propio formato.
 * Su interfaz es incompatible con {@code PasarelaPago}.
 */
public class PayPalSdk {
    private final AtomicInteger secuencia = new AtomicInteger(1000);

    public PayPalReceipt makePayment(String payerEmail, double amount, String currencyCode) {
        if (payerEmail == null || !payerEmail.contains("@"))
            return new PayPalReceipt(null, "DECLINED", "Invalid payer email");
        if (amount <= 0) return new PayPalReceipt(null, "DECLINED", "Invalid amount");
        return new PayPalReceipt("PAYID-" + secuencia.incrementAndGet(), "COMPLETED",
                String.format(java.util.Locale.US, "Charged %.2f %s", amount, currencyCode));
    }
}
