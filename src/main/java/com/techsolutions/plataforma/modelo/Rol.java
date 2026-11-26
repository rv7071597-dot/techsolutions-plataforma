package com.techsolutions.plataforma.modelo;

/**
 * Roles del sistema. Cada rol conoce su nivel de acceso a reportes
 * (GRASP Experto en información: evita condicionales repartidos por el código).
 */
public enum Rol {
    GERENTE("Gerente", NivelAcceso.COMPLETO),
    CONTADOR("Contador", NivelAcceso.COMPLETO),
    COMPRAS("Compras", NivelAcceso.RESUMEN),
    VENDEDOR("Vendedor", NivelAcceso.RESUMEN),
    ADMIN("Administrador", NivelAcceso.NINGUNO);

    private final String etiqueta;
    private final NivelAcceso accesoReportes;

    Rol(String etiqueta, NivelAcceso accesoReportes) {
        this.etiqueta = etiqueta;
        this.accesoReportes = accesoReportes;
    }

    public String getEtiqueta() { return etiqueta; }
    public NivelAcceso getAccesoReportes() { return accesoReportes; }
}
