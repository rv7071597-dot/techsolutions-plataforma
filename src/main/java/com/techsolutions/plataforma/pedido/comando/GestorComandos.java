package com.techsolutions.plataforma.pedido.comando;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * PATRÓN COMMAND – Invoker. Ejecuta comandos, los registra en el historial (RF7),
 * permite encolarlos para ejecutarlos después y deshacer el último.
 * No conoce las clases concretas de comando: solo la interfaz {@link ComandoPedido}.
 */
public class GestorComandos {
    private final Deque<ComandoPedido> pilaDeshacer = new ArrayDeque<>();
    private final Queue<ComandoPedido> cola = new ArrayDeque<>();
    private final List<RegistroComando> historial = new ArrayList<>();
    private final AtomicLong secuencia = new AtomicLong();

    public synchronized void ejecutar(ComandoPedido c, String usuario) {
        try {
            c.ejecutar();
            pilaDeshacer.push(c);
            registrar(usuario, "EJECUTADO", c.descripcion(), "OK");
        } catch (RuntimeException e) {
            registrar(usuario, "RECHAZADO", c.descripcion(), e.getMessage());
            throw e;
        }
    }

    public synchronized void encolar(ComandoPedido c, String usuario) {
        cola.add(c);
        registrar(usuario, "ENCOLADO", c.descripcion(), "En espera (" + cola.size() + " en cola)");
    }

    /** Ejecuta en orden los comandos encolados. Un comando que falla no detiene a los siguientes. */
    public synchronized List<String> ejecutarCola(String usuario) {
        List<String> resultados = new ArrayList<>();
        while (!cola.isEmpty()) {
            ComandoPedido c = cola.poll();
            try {
                ejecutar(c, usuario);
                resultados.add("OK: " + c.descripcion());
            } catch (RuntimeException e) {
                resultados.add("ERROR: " + c.descripcion() + " → " + e.getMessage());
            }
        }
        return resultados;
    }

    public synchronized String deshacer(String usuario) {
        ComandoPedido c = pilaDeshacer.peek();
        if (c == null) throw new IllegalStateException("No hay acciones para deshacer");
        c.deshacer();
        pilaDeshacer.pop();
        registrar(usuario, "DESHECHO", c.descripcion(), "OK");
        return c.descripcion();
    }

    public synchronized List<RegistroComando> historial() {
        List<RegistroComando> copia = new ArrayList<>(historial);
        java.util.Collections.reverse(copia);
        return copia;
    }

    public synchronized int enCola() { return cola.size(); }
    public synchronized int deshacibles() { return pilaDeshacer.size(); }

    private void registrar(String usuario, String tipo, String descripcion, String resultado) {
        historial.add(new RegistroComando(secuencia.incrementAndGet(), LocalDateTime.now(), usuario, tipo, descripcion, resultado));
    }
}
