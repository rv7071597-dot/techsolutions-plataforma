package com.techsolutions.plataforma.pago;

/**
 * PATRÓN ADAPTER – Target (interfaz común).
 * El sistema solo conoce esta interfaz; cada pasarela externa se adapta a ella (RF1).
 */
public interface PasarelaPago {
    String codigo();
    String nombre();
    ResultadoPago pagar(SolicitudPago solicitud);
}
