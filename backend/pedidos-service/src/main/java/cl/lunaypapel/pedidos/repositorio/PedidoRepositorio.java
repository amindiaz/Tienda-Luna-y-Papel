package cl.lunaypapel.pedidos.repositorio;

import cl.lunaypapel.pedidos.modelo.EstadoPedido;
import cl.lunaypapel.pedidos.modelo.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepositorio extends JpaRepository<Pedido, Long> {
    List<Pedido> findAllByOrderByIdDesc();

    List<Pedido> findByEstadoOrderByIdDesc(EstadoPedido estado);

    List<Pedido> findByClienteIdOrderByIdDesc(Long clienteId);
}
