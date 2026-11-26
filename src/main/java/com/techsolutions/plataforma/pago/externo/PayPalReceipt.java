package com.techsolutions.plataforma.pago.externo;

/** Recibo con el formato propio de PayPal (inglés, estados COMPLETED/DECLINED). */
public record PayPalReceipt(String transactionId, String status, String detail) {
    public boolean isCompleted() { return "COMPLETED".equals(status); }
}
