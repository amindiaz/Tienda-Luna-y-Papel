package cl.lunaypapel.pedidos.dto;

import cl.lunaypapel.pedidos.modelo.EstadoPedido;
import cl.lunaypapel.pedidos.modelo.Pedido;
import java.time.Instant;
import java.util.List;

public record PedidoRespuesta(
        Long id, String clienteCorreo, String nombre, String correo, String productoId, String nombreProducto,
        int precioUnitario, int cantidad, int total, String comentario, EstadoPedido estado,
        List<EstadoPedido> estadosSiguientes, Instant creadoEn, Instant actualizadoEn) {

    public static PedidoRespuesta de(Pedido p) {
        return new PedidoRespuesta(p.getId(), p.getClienteCorreo(), p.getNombreContacto(), p.getCorreoContacto(),
                p.getProductoId(), p.getNombreProducto(), p.getPrecioUnitario(), p.getCantidad(), p.getTotal(),
                p.getComentario(), p.getEstado(), p.getEstado().siguientes().stream().sorted().toList(),
                p.getCreadoEn(), p.getActualizadoEn());
    }
}
