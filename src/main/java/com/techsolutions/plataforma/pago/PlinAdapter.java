package com.techsolutions.plataforma.pago;

import com.techsolutions.plataforma.modelo.Dinero;
import com.techsolutions.plataforma.pago.externo.PlinClient;

/** PATRÓN ADAPTER – Adapter. Adapta el boolean + código consultado aparte de Plin a ResultadoPago. */
public class PlinAdapter implements PasarelaPago {
    private final PlinClient cliente;

    public PlinAdapter(PlinClient cliente) { this.cliente = cliente; }

    @Override public String codigo() { return "PLIN"; }
    @Override public String nombre() { return "Plin"; }

    @Override
    public synchronized ResultadoPago pagar(SolicitudPago s) {
        boolean ok = cliente.transferir(s.cuenta(), s.montoSoles());
        return new ResultadoPago(ok, codigo(), cliente.getUltimoCodigo(), Dinero.redondear(s.montoSoles()), "PEN",
                ok ? "Transferencia Plin confirmada" : "Plin rechazó la operación: " + cliente.getUltimoError());
    }
}
