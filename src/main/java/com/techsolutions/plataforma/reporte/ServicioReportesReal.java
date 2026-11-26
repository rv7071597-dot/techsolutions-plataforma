package com.techsolutions.plataforma.reporte;

import com.techsolutions.plataforma.modelo.Credenciales;
import com.techsolutions.plataforma.modelo.Dinero;
import com.techsolutions.plataforma.modelo.NivelAcceso;
import com.techsolutions.plataforma.pedido.Pedido;
import com.techsolutions.plataforma.repositorio.PedidoRepositorio;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * PATRÓN PROXY – RealSubject. Calcula el reporte completo recorriendo todos los pedidos (operación costosa).
 * No valida accesos: esa responsabilidad es del proxy.
 */
public class ServicioReportesReal implements ServicioReportes {
    private final PedidoRepositorio pedidos;
    private final AtomicInteger generaciones = new AtomicInteger();

    public ServicioReportesReal(PedidoRepositorio pedidos) {
        this.pedidos = pedidos;
    }

    @Override
    public ReporteFinanciero generar(Credenciales credenciales, String periodo) {
        YearMonth mes = parsear(periodo);
        generaciones.incrementAndGet();
        List<Pedido> delMes = pedidos.todos().stream()
                .filter(p -> YearMonth.from(p.getFecha()).equals(mes)).toList();
        List<Pedido> pagados = delMes.stream().filter(p -> "PAGADO".equals(p.getEstado().nombre())).toList();

        BigDecimal ventas = Dinero.redondear(pagados.stream().map(Pedido::total).reduce(BigDecimal.ZERO, BigDecimal::add));
        BigDecimal costo = Dinero.redondear(pagados.stream().map(Pedido::costoTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
        Map<String, BigDecimal> porPasarela = new TreeMap<>();
        pagados.forEach(p -> porPasarela.merge(p.getPasarelaPago(), p.total(), BigDecimal::add));
        Map<String, Integer> porEstado = new TreeMap<>();
        delMes.forEach(p -> porEstado.merge(p.getEstado().nombre(), 1, Integer::sum));
        List<Map<String, Object>> detalle = pagados.stream().map(p -> {
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("pedido", p.getId());
            fila.put("cliente", p.getCliente());
            fila.put("pasarela", p.getPasarelaPago());
            fila.put("total", p.total());
            fila.put("costo", p.costoTotal());
            fila.put("margen", Dinero.redondear(p.total().subtract(p.costoTotal())));
            return fila;
        }).toList();

        return new ReporteFinanciero(mes.toString(), NivelAcceso.COMPLETO, LocalDateTime.now(), false, pagados.size(),
                ventas, costo, Dinero.redondear(ventas.subtract(costo)), porPasarela, porEstado, detalle);
    }

    private YearMonth parsear(String periodo) {
        try {
            return YearMonth.parse(periodo);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("El periodo debe tener el formato AAAA-MM, por ejemplo 2026-11");
        }
    }

    public int getGeneraciones() { return generaciones.get(); }
}
