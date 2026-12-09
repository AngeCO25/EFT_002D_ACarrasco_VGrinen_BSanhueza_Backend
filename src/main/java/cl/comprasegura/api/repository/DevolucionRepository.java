package cl.comprasegura.api.repository;

import cl.comprasegura.api.model.Devolucion;
import cl.comprasegura.api.model.EstadoDevolucion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DevolucionRepository extends JpaRepository<Devolucion, Long> {

    List<Devolucion> findByPedidoItemPedidoUsuarioIdOrderByFechaSolicitudDesc(Long usuarioId);

    List<Devolucion> findByEstadoOrderByFechaSolicitudDesc(EstadoDevolucion estado);

    List<Devolucion> findAllByOrderByFechaSolicitudDesc();
}
