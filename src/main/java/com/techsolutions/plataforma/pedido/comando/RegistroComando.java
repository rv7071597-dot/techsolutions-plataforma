package com.techsolutions.plataforma.pedido.comando;

import java.time.LocalDateTime;

/** Entrada del historial de comandos. */
public record RegistroComando(long numero, LocalDateTime fecha, String usuario, String tipo, String descripcion, String resultado) { }
