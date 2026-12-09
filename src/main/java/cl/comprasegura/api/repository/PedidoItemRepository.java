package cl.comprasegura.api.repository;

import cl.comprasegura.api.model.PedidoItem;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoItemRepository extends JpaRepository<PedidoItem, Long> {

    @Query("select i.codigoProducto, i.nombreProducto, sum(i.cantidad), sum(i.precioUnitario * i.cantidad) " +
           "from PedidoItem i where i.pedido.fecha between :desde and :hasta " +
           "group by i.codigoProducto, i.nombreProducto order by sum(i.precioUnitario * i.cantidad) desc")
    List<Object[]> resumenPorProducto(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query("select coalesce(sum(i.precioUnitario * i.cantidad), 0) from PedidoItem i " +
           "where i.pedido.fecha between :desde and :hasta")
    Long totalVentas(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query("select coalesce(sum(i.cantidad), 0) from PedidoItem i where i.pedido.fecha between :desde and :hasta")
    Long unidadesVendidas(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
