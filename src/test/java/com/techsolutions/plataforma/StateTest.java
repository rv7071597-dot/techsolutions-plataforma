package com.techsolutions.plataforma;

import static org.junit.jupiter.api.Assertions.*;

import com.techsolutions.plataforma.pedido.Pedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Patrón State: el pedido cambia su comportamiento según su estado interno. */
class StateTest {
    private Pedido pedido;

    @BeforeEach
    void preparar() {
        pedido = new Pedido("P-0001", "Ana", LocalDateTime.now(), "Estándar");
        pedido.agregarLinea("ACC-200", "Mouse", 2, new BigDecimal("60"), new BigDecimal("30"));
    }

    @Test
    void pendienteAdmiteDescuentoYNoPuedePagarse() {
        assertDoesNotThrow(() -> pedido.aplicarDescuento(new BigDecimal("10")));
        assertThrows(IllegalStateException.class, pedido::verificarPagable);
    }

    @Test
    void procesadoNoAdmiteDescuentoPeroSiPago() {
        pedido.procesar();
        assertThrows(IllegalStateException.class, () -> pedido.aplicarDescuento(new BigDecimal("5")));
        pedido.registrarPago("Yape", "YP1");
        assertEquals("PAGADO", pedido.getEstado().nombre());
    }

    @Test
    void pagadoNoSeCancelaNiSeRevierte() {
        pedido.procesar();
        var antes = pedido.crearMemento("procesado");
        pedido.registrarPago("Yape", "YP1");
        assertThrows(IllegalStateException.class, pedido::cancelar);
        assertThrows(IllegalStateException.class, () -> pedido.restaurar(antes));
    }

    @Test
    void canceladoNoSeProcesa() {
        pedido.cancelar();
        assertThrows(IllegalStateException.class, pedido::procesar);
        assertFalse(pedido.getEstado().stockDescontado());
    }
}
