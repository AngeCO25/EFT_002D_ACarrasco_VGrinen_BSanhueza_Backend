package cl.comprasegura.api.dto;

import java.util.List;

public record ReporteVentasResponse(long totalVentas, long unidadesVendidas, List<LineaProducto> porProducto) {

    public record LineaProducto(String codigo, String nombre, long unidades, long total) {
    }
}
