package com.techsolutions.plataforma.inventario;

import com.techsolutions.plataforma.modelo.Notificacion;
import com.techsolutions.plataforma.modelo.Rol;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/** Bandeja de notificaciones por rol (GRASP Fabricación pura). */
public class CentroNotificaciones {
    private final List<Notificacion> notificaciones = new CopyOnWriteArrayList<>();
    private final AtomicLong secuencia = new AtomicLong();

    public void enviar(Rol destinatario, String mensaje, String codigoProducto) {
        notificaciones.add(new Notificacion(secuencia.incrementAndGet(), destinatario, mensaje, codigoProducto, LocalDateTime.now()));
    }

    public List<Notificacion> para(Rol rol) {
        return notificaciones.stream().filter(n -> n.destinatario() == rol)
                .sorted((a, b) -> Long.compare(b.id(), a.id())).toList();
    }

    public List<Notificacion> todas() { return List.copyOf(notificaciones); }
}
