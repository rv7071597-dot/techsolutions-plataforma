package com.techsolutions.plataforma.config;

import com.techsolutions.plataforma.aplicacion.ControladorPedidos;
import com.techsolutions.plataforma.modelo.Dinero;
import com.techsolutions.plataforma.modelo.Producto;
import com.techsolutions.plataforma.pago.ServicioPagos;
import com.techsolutions.plataforma.repositorio.ProductoRepositorio;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** Datos de ejemplo que se cargan al iniciar (catálogo de 14 productos y 4 pedidos). */
public final class DatosDemo {
    private DatosDemo() { }

    public static void cargar(ProductoRepositorio productos, ControladorPedidos pedidos, ServicioPagos pagos) {
        Object[][] catalogo = {
                {"LAP-100", "Laptop Lenovo IdeaPad 3", "LAPTOP", "2499.00", "1850.00", 12, 4},
                {"LAP-110", "Laptop HP 15 Ryzen 5", "LAPTOP", "2799.00", "2100.00", 9, 3},
                {"LAP-120", "MacBook Air M3", "LAPTOP", "5299.00", "4300.00", 5, 2},
                {"SMP-300", "Smartphone Samsung Galaxy A55", "SMARTPHONE", "1599.00", "1150.00", 10, 8},
                {"SMP-310", "Smartphone Xiaomi Redmi Note 13", "SMARTPHONE", "899.00", "620.00", 25, 6},
                {"SMP-320", "iPhone 15 128 GB", "SMARTPHONE", "3899.00", "3200.00", 6, 3},
                {"ACC-200", "Mouse inalámbrico Logitech M185", "ACCESORIO", "59.90", "32.00", 80, 15},
                {"ACC-210", "Teclado mecánico Redragon", "ACCESORIO", "149.00", "88.00", 40, 10},
                {"ACC-220", "Audífonos Bluetooth JBL Tune 520", "ACCESORIO", "229.00", "150.00", 30, 8},
                {"ACC-230", "Cargador USB-C 65 W", "ACCESORIO", "119.00", "60.00", 50, 12},
                {"NET-500", "Router TP-Link Archer AX55", "REDES", "389.00", "260.00", 15, 5},
                {"NET-510", "Switch 8 puertos TP-Link", "REDES", "129.00", "75.00", 22, 6},
                {"TAB-600", "Tablet Samsung Galaxy Tab A9", "TABLET", "899.00", "640.00", 8, 3},
                {"TAB-610", "iPad 10.ª generación", "TABLET", "1999.00", "1600.00", 4, 2},
        };
        for (Object[] f : catalogo) {
            productos.guardar(new Producto((String) f[0], (String) f[1], (String) f[2],
                    new BigDecimal((String) f[3]), Dinero.de((String) f[4]), (Integer) f[5], (Integer) f[6]));
        }

        String p1 = pedidos.crear("Ana Torres", items("LAP-100", 1, "ACC-200", 2), "vendedor").getId();
        pedidos.procesar(p1, "vendedor");
        pagos.pagar(p1, "YAPE", "987654321");

        String p2 = pedidos.crear("Inversiones Lima SAC", items("SMP-300", 3), "vendedor").getId();
        pedidos.procesar(p2, "vendedor");                      // deja SMP-300 bajo su mínimo → alerta (Observer)
        pagos.pagar(p2, "PAYPAL", "compras@inversioneslima.pe");

        String p3 = pedidos.crear("Carlos Ruiz", items("NET-500", 2), "vendedor").getId();
        pedidos.procesar(p3, "vendedor");

        String p4 = pedidos.crear("Bodega Doña Rosa", items("ACC-210", 5, "ACC-230", 2), "vendedor").getId();
        pedidos.aplicarDescuento(p4, new BigDecimal("5"), "vendedor");
    }

    private static Map<String, Integer> items(Object... pares) {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) m.put((String) pares[i], (Integer) pares[i + 1]);
        return m;
    }
}
