package cl.lunaypapel.pedidos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifica la reserva de stock en inventario-service. */
    @Column(nullable = false, unique = true, length = 36)
    private String referencia;

    /** Dueño del pedido: sale del token, nunca del formulario. */
    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "cliente_correo", nullable = false, length = 120)
    private String clienteCorreo;

    @Column(name = "nombre_contacto", nullable = false, length = 80)
    private String nombreContacto;

    @Column(name = "correo_contacto", nullable = false, length = 120)
    private String correoContacto;

    @Column(name = "producto_id", nullable = false, length = 60)
    private String productoId;

    /** Copia del nombre y del precio al comprar: el historial no cambia si cambia el catálogo. */
    @Column(name = "nombre_producto", nullable = false, length = 60)
    private String nombreProducto;

    @Column(name = "precio_unitario", nullable = false)
    private int precioUnitario;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false)
    private int total;

    @Column(length = 300)
    private String comentario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado = EstadoPedido.PENDIENTE;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn = Instant.now();

    /** Evita que dos cambios simultáneos se pisen. */
    @Version
    private long version;
}
