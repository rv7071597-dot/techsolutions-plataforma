package com.techsolutions.plataforma.pago;

import com.techsolutions.plataforma.pedido.HistorialVersiones;
import com.techsolutions.plataforma.pedido.Pedido;
import com.techsolutions.plataforma.repositorio.PedidoRepositorio;

/**
 * PATRÓN ADAPTER – Client. Cobra pedidos usando solo la interfaz {@link PasarelaPago}:
 * no sabe si detrás hay PayPal, Yape, Plin o una pasarela nueva.
 */
public class ServicioPagos {
    private final GestorPasarelas pasarelas;
    private final PedidoRepositorio pedidos;
    private final HistorialVersiones versiones;

    public ServicioPagos(GestorPasarelas pasarelas, PedidoRepositorio pedidos, HistorialVersiones versiones) {
        this.pasarelas = pasarelas;
        this.pedidos = pedidos;
        this.versiones = versiones;
    }

    public ResultadoPago pagar(String pedidoId, String codigoPasarela, String cuenta) {
        Pedido pedido = pedidos.obtener(pedidoId);
        pedido.verificarPagable();                                   // el ESTADO decide si se puede pagar
        PasarelaPago pasarela = pasarelas.obtener(codigoPasarela);   // falla si está deshabilitada (RF2)
        ResultadoPago r = pasarela.pagar(new SolicitudPago(pedido.getId(), pedido.total(), cuenta,
                "Pedido " + pedido.getId() + " - TechSolutions"));
        if (r.exitoso()) {
            pedido.registrarPago(pasarela.nombre(), r.codigoOperacion());
            versiones.guardar(pedido.getId(), pedido.crearMemento("Pagado con " + pasarela.nombre()));
            pedidos.marcarCambio();
        }
        return r;
    }
}
