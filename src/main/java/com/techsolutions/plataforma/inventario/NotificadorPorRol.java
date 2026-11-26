package com.techsolutions.plataforma.inventario;

import com.techsolutions.plataforma.modelo.Rol;

/**
 * PATRÓN OBSERVER – ConcreteObserver. Envía la alerta de stock bajo a los usuarios de un rol.
 * Se registran dos instancias: una para Gerente y otra para Compras (RF5).
 */
public class NotificadorPorRol implements ObservadorStock {
    private final Rol rol;
    private final CentroNotificaciones centro;

    public NotificadorPorRol(Rol rol, CentroNotificaciones centro) {
        this.rol = rol;
        this.centro = centro;
    }

    @Override
    public void stockBajo(EventoStock e) {
        centro.enviar(rol, String.format("Stock bajo: %s (%s) tiene %d unidades; mínimo %d. Reponer pronto.",
                e.nombreProducto(), e.codigoProducto(), e.stockActual(), e.stockMinimo()), e.codigoProducto());
    }

    public Rol getRol() { return rol; }
}
