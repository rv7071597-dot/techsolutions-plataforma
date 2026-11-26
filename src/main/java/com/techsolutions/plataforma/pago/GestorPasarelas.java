package com.techsolutions.plataforma.pago;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registro de pasarelas (RF2). Recibe cualquier implementación de {@link PasarelaPago}:
 * para agregar una pasarela nueva basta crear su adaptador; este gestor y el cliente no cambian
 * (GRASP Variaciones protegidas).
 */
public class GestorPasarelas {
    private final Map<String, PasarelaPago> pasarelas = new LinkedHashMap<>();
    private final Set<String> habilitadas = ConcurrentHashMap.newKeySet();

    public GestorPasarelas(Collection<? extends PasarelaPago> disponibles) {
        disponibles.forEach(this::registrar);
    }

    public final void registrar(PasarelaPago p) {
        pasarelas.put(p.codigo(), p);
        habilitadas.add(p.codigo());
    }

    /** RF2: el administrador habilita o deshabilita una pasarela. */
    public void habilitar(String codigo, boolean habilitada) {
        String c = existente(codigo);
        if (habilitada) habilitadas.add(c); else habilitadas.remove(c);
    }

    public PasarelaPago obtener(String codigo) {
        String c = existente(codigo);
        if (!habilitadas.contains(c)) throw new IllegalStateException("La pasarela " + pasarelas.get(c).nombre() + " está deshabilitada");
        return pasarelas.get(c);
    }

    public boolean estaHabilitada(String codigo) { return habilitadas.contains(existente(codigo)); }

    public List<Map<String, Object>> estado() {
        return pasarelas.values().stream()
                .map(p -> Map.<String, Object>of("codigo", p.codigo(), "nombre", p.nombre(), "habilitada", habilitadas.contains(p.codigo())))
                .toList();
    }

    private String existente(String codigo) {
        String c = codigo == null ? "" : codigo.trim().toUpperCase();
        if (!pasarelas.containsKey(c)) throw new IllegalArgumentException("Pasarela no registrada: " + codigo);
        return c;
    }
}
