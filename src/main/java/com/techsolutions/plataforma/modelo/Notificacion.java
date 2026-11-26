package com.techsolutions.plataforma.modelo;

import java.time.LocalDateTime;

public record Notificacion(long id, Rol destinatario, String mensaje, String codigoProducto, LocalDateTime fecha) { }
