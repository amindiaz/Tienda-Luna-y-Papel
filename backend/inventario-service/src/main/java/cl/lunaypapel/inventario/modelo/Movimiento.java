package cl.lunaypapel.inventario.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "movimientos")
@Getter
@Setter
@NoArgsConstructor
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "producto_id", nullable = false, length = 60)
    private String productoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    /** Positivo si entran unidades, negativo si salen. */
    @Column(nullable = false)
    private int cambio;

    @Column(name = "cantidad_resultante", nullable = false)
    private int cantidadResultante;

    /** Referencia del pedido o correo de quien hizo el ajuste. */
    @Column(length = 120)
    private String origen;

    @Column(nullable = false)
    private Instant fecha = Instant.now();
}
