package cl.comprasegura.api.dto;

import cl.comprasegura.api.model.Devolucion;
import cl.comprasegura.api.model.EstadoDevolucion;
import java.time.LocalDateTime;

public record DevolucionResponse(Long id, Long pedidoId, String codigoProducto, String nombreProducto,
                                 Integer cantidad, String motivo, EstadoDevolucion estado,
                                 LocalDateTime fechaSolicitud, LocalDateTime fechaResolucion) {

    public static DevolucionResponse de(Devolucion d) {
        return new DevolucionResponse(d.getId(), d.getPedidoItem().getPedido().getId(),
                d.getPedidoItem().getCodigoProducto(), d.getPedidoItem().getNombreProducto(),
                d.getCantidad(), d.getMotivo(), d.getEstado(), d.getFechaSolicitud(), d.getFechaResolucion());
    }
}
