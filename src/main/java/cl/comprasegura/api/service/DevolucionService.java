package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.DevolucionRequest;
import cl.comprasegura.api.dto.DevolucionResponse;
import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.Devolucion;
import cl.comprasegura.api.model.EstadoDevolucion;
import cl.comprasegura.api.model.PedidoItem;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.repository.DevolucionRepository;
import cl.comprasegura.api.repository.PedidoItemRepository;
import cl.comprasegura.api.repository.ProductoRepository;
import cl.comprasegura.api.web.UsuarioActual;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DevolucionService {

    private final DevolucionRepository devolucionRepository;
    private final PedidoItemRepository pedidoItemRepository;
    private final ProductoRepository productoRepository;

    public DevolucionService(DevolucionRepository devolucionRepository, PedidoItemRepository pedidoItemRepository,
                             ProductoRepository productoRepository) {
        this.devolucionRepository = devolucionRepository;
        this.pedidoItemRepository = pedidoItemRepository;
        this.productoRepository = productoRepository;
    }

    /** El cliente solicita la devolucion de un producto de uno de sus pedidos. */
    public DevolucionResponse solicitar(DevolucionRequest req, UsuarioActual usuario) {
        PedidoItem item = pedidoItemRepository.findById(req.pedidoItemId())
                .orElseThrow(() -> ApiException.notFound("El producto del pedido no existe."));

        if (!item.getPedido().getUsuario().getId().equals(usuario.getId())) {
            throw ApiException.forbidden("No puede solicitar la devolucion de un pedido que no es suyo.");
        }
        if (req.cantidad() > item.getCantidad()) {
            throw ApiException.badRequest("No puede devolver mas unidades de las que compro.");
        }

        Devolucion devolucion = new Devolucion();
        devolucion.setPedidoItem(item);
        devolucion.setCantidad(req.cantidad());
        devolucion.setMotivo(req.motivo().trim());

        return DevolucionResponse.de(devolucionRepository.save(devolucion));
    }

    @Transactional(readOnly = true)
    public List<DevolucionResponse> listar(EstadoDevolucion estado, UsuarioActual usuario) {
        List<Devolucion> encontradas;
        if (usuario.getRol() == Rol.ADMIN) {
            encontradas = (estado == null)
                    ? devolucionRepository.findAllByOrderByFechaSolicitudDesc()
                    : devolucionRepository.findByEstadoOrderByFechaSolicitudDesc(estado);
        } else {
            encontradas = devolucionRepository.findByPedidoItemPedidoUsuarioIdOrderByFechaSolicitudDesc(usuario.getId());
        }
        return encontradas.stream().map(DevolucionResponse::de).toList();
    }

    public DevolucionResponse aprobar(Long id) {
        Devolucion devolucion = buscarSolicitada(id);
        devolucion.setEstado(EstadoDevolucion.APROBADA);
        devolucion.setFechaResolucion(LocalDateTime.now());
        // Se devuelve el stock al proveedor
        productoRepository.sumarStock(devolucion.getPedidoItem().getCodigoProducto(), devolucion.getCantidad());
        return DevolucionResponse.de(devolucionRepository.save(devolucion));
    }

    public DevolucionResponse rechazar(Long id) {
        Devolucion devolucion = buscarSolicitada(id);
        devolucion.setEstado(EstadoDevolucion.RECHAZADA);
        devolucion.setFechaResolucion(LocalDateTime.now());
        return DevolucionResponse.de(devolucionRepository.save(devolucion));
    }

    /** El cliente puede arrepentirse mientras nadie la ha revisado todavia. */
    public void cancelar(Long id, UsuarioActual usuario) {
        Devolucion devolucion = buscarSolicitada(id);
        if (!devolucion.getPedidoItem().getPedido().getUsuario().getId().equals(usuario.getId())) {
            throw ApiException.forbidden("No puede cancelar una devolucion que no es suya.");
        }
        devolucionRepository.delete(devolucion);
    }

    private Devolucion buscarSolicitada(Long id) {
        Devolucion devolucion = devolucionRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("La devolucion no existe."));
        if (devolucion.getEstado() != EstadoDevolucion.SOLICITADA) {
            throw ApiException.badRequest("Esta devolucion ya fue resuelta.");
        }
        return devolucion;
    }
}
