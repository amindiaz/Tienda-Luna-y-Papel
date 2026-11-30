package cl.lunaypapel.pedidos.servicio;

import cl.lunaypapel.comun.errores.AccesoDenegadoException;
import cl.lunaypapel.comun.errores.ConflictoException;
import cl.lunaypapel.comun.errores.NoEncontradoException;
import cl.lunaypapel.comun.errores.SolicitudInvalidaException;
import cl.lunaypapel.comun.seguridad.UsuarioToken;
import cl.lunaypapel.pedidos.cliente.ClienteInventario;
import cl.lunaypapel.pedidos.cliente.ClienteProductos;
import cl.lunaypapel.pedidos.dto.CambioPedidoSolicitud;
import cl.lunaypapel.pedidos.dto.PedidoRespuesta;
import cl.lunaypapel.pedidos.dto.PedidoSolicitud;
import cl.lunaypapel.pedidos.modelo.EstadoPedido;
import cl.lunaypapel.pedidos.modelo.Pedido;
import cl.lunaypapel.pedidos.repositorio.PedidoRepositorio;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Cada pedido vive en dos bases de datos (pedidos e inventario), así que no hay una sola
 * transacción: primero se cambia la reserva y, si después no se puede guardar el pedido,
 * se deja la reserva igual a lo que quedó guardado (compensación).
 */
@Service
public class PedidoServicio {

    private static final Logger registro = LoggerFactory.getLogger(PedidoServicio.class);

    private final PedidoRepositorio pedidos;
    private final ClienteProductos productos;
    private final ClienteInventario inventario;

    public PedidoServicio(PedidoRepositorio pedidos, ClienteProductos productos, ClienteInventario inventario) {
        this.pedidos = pedidos;
        this.productos = productos;
        this.inventario = inventario;
    }

    public List<PedidoRespuesta> listar(EstadoPedido estado) {
        List<Pedido> lista = estado == null ? pedidos.findAllByOrderByIdDesc()
                : pedidos.findByEstadoOrderByIdDesc(estado);
        return lista.stream().map(PedidoRespuesta::de).toList();
    }

    public List<PedidoRespuesta> propios(UsuarioToken usuario) {
        return pedidos.findByClienteIdOrderByIdDesc(usuario.id()).stream().map(PedidoRespuesta::de).toList();
    }

    public PedidoRespuesta obtener(Long id, UsuarioToken usuario) {
        return PedidoRespuesta.de(buscarPermitido(id, usuario));
    }

    public PedidoRespuesta crear(PedidoSolicitud datos, UsuarioToken usuario) {
        // El precio siempre se consulta al catálogo: no se confía en lo que envíe el navegador.
        var producto = productos.buscar(datos.productoId())
                .orElseThrow(() -> new SolicitudInvalidaException("El producto elegido no está en el catálogo"));

        Pedido pedido = new Pedido();
        pedido.setReferencia(UUID.randomUUID().toString());
        pedido.setClienteId(usuario.id());
        pedido.setClienteCorreo(usuario.correo());
        pedido.setNombreContacto(datos.nombre().trim());
        pedido.setCorreoContacto(datos.correo().trim());
        pedido.setProductoId(producto.id());
        pedido.setNombreProducto(producto.nombre());
        pedido.setPrecioUnitario(producto.precio());
        pedido.setCantidad(datos.cantidad());
        pedido.setTotal(Math.multiplyExact(producto.precio(), datos.cantidad()));
        pedido.setComentario(limpiar(datos.comentario()));

        inventario.reservar(pedido.getReferencia(), pedido.getProductoId(), pedido.getCantidad());
        try {
            return PedidoRespuesta.de(pedidos.saveAndFlush(pedido));
        } catch (RuntimeException e) {
            compensar(() -> inventario.liberar(pedido.getReferencia()), pedido.getReferencia());
            throw e;
        }
    }

    /** El cliente puede editar su pedido mientras esté PENDIENTE; el personal, hasta que esté listo. */
    public PedidoRespuesta actualizar(Long id, CambioPedidoSolicitud datos, UsuarioToken usuario) {
        Pedido pedido = buscarPermitido(id, usuario);
        boolean editable = pedido.getEstado() == EstadoPedido.PENDIENTE
                || (usuario.esPersonal() && pedido.getEstado() == EstadoPedido.EN_PREPARACION);
        if (!editable) {
            throw new ConflictoException("El pedido ya no se puede editar");
        }
        boolean cambiaCantidad = pedido.getCantidad() != datos.cantidad();

        pedido.setNombreContacto(datos.nombre().trim());
        pedido.setCorreoContacto(datos.correo().trim());
        pedido.setComentario(limpiar(datos.comentario()));
        pedido.setCantidad(datos.cantidad());
        pedido.setTotal(Math.multiplyExact(pedido.getPrecioUnitario(), datos.cantidad()));

        if (cambiaCantidad) {
            inventario.reservar(pedido.getReferencia(), pedido.getProductoId(), pedido.getCantidad());
        }
        return guardar(pedido);
    }

    public PedidoRespuesta cancelar(Long id, UsuarioToken usuario) {
        Pedido pedido = buscarPermitido(id, usuario);
        if (!usuario.esPersonal() && pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new ConflictoException("Solo puedes cancelar pedidos pendientes");
        }
        return pasarA(pedido, EstadoPedido.CANCELADO);
    }

    public PedidoRespuesta cambiarEstado(Long id, EstadoPedido nuevo) {
        return pasarA(buscar(id), nuevo);
    }

    public void eliminar(Long id) {
        Pedido pedido = buscar(id);
        // Lo entregado ya salió de la tienda: ese stock no vuelve.
        if (pedido.getEstado() != EstadoPedido.ENTREGADO) {
            inventario.liberar(pedido.getReferencia());
        }
        try {
            pedidos.delete(pedido);
        } catch (RuntimeException e) {
            compensar(() -> sincronizar(id, pedido.getReferencia()), pedido.getReferencia());
            throw e;
        }
    }

    private PedidoRespuesta pasarA(Pedido pedido, EstadoPedido nuevo) {
        if (!pedido.getEstado().siguientes().contains(nuevo)) {
            throw new ConflictoException("Un pedido " + pedido.getEstado() + " no puede pasar a " + nuevo);
        }
        pedido.setEstado(nuevo);
        if (nuevo == EstadoPedido.CANCELADO) {
            inventario.liberar(pedido.getReferencia());
        }
        return guardar(pedido);
    }

    private PedidoRespuesta guardar(Pedido pedido) {
        pedido.setActualizadoEn(Instant.now());
        try {
            return PedidoRespuesta.de(pedidos.saveAndFlush(pedido));
        } catch (RuntimeException e) {
            compensar(() -> sincronizar(pedido.getId(), pedido.getReferencia()), pedido.getReferencia());
            throw e;
        }
    }

    /** Deja la reserva de acuerdo con lo que realmente quedó guardado. */
    private void sincronizar(Long id, String referencia) {
        Pedido guardado = pedidos.findById(id).orElse(null);
        if (guardado == null || guardado.getEstado() == EstadoPedido.CANCELADO) {
            inventario.liberar(referencia);
        } else {
            inventario.reservar(referencia, guardado.getProductoId(), guardado.getCantidad());
        }
    }

    private void compensar(Runnable accion, String referencia) {
        try {
            accion.run();
        } catch (RuntimeException e) {
            registro.error("No se pudo corregir la reserva {}: revisar a mano. {}", referencia, e.getMessage());
        }
    }

    private Pedido buscar(Long id) {
        return pedidos.findById(id).orElseThrow(() -> new NoEncontradoException("No existe ese pedido"));
    }

    private Pedido buscarPermitido(Long id, UsuarioToken usuario) {
        Pedido pedido = buscar(id);
        if (!usuario.esPersonal() && !pedido.getClienteId().equals(usuario.id())) {
            throw new AccesoDenegadoException("Ese pedido es de otra persona");
        }
        return pedido;
    }

    private String limpiar(String comentario) {
        return comentario == null || comentario.isBlank() ? null : comentario.trim();
    }
}
