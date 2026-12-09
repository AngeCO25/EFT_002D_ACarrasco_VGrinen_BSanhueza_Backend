package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.ReporteVentasResponse;
import cl.comprasegura.api.dto.ReporteVentasResponse.LineaProducto;
import cl.comprasegura.api.repository.PedidoItemRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReporteVentasService {

    private final PedidoItemRepository pedidoItemRepository;

    public ReporteVentasService(PedidoItemRepository pedidoItemRepository) {
        this.pedidoItemRepository = pedidoItemRepository;
    }

    /** Si no se indica rango, usa el mes actual completo. */
    public ReporteVentasResponse generar(LocalDate desde, LocalDate hasta) {
        LocalDate desdeReal = (desde != null) ? desde : LocalDate.now().withDayOfMonth(1);
        LocalDate hastaReal = (hasta != null) ? hasta : LocalDate.now();

        LocalDateTime inicio = desdeReal.atStartOfDay();
        LocalDateTime fin = hastaReal.atTime(LocalTime.MAX);

        List<LineaProducto> lineas = pedidoItemRepository.resumenPorProducto(inicio, fin).stream()
                .map(fila -> new LineaProducto((String) fila[0], (String) fila[1],
                        ((Number) fila[2]).longValue(), ((Number) fila[3]).longValue()))
                .toList();

        long total = pedidoItemRepository.totalVentas(inicio, fin);
        long unidades = pedidoItemRepository.unidadesVendidas(inicio, fin);

        return new ReporteVentasResponse(total, unidades, lineas);
    }
}
