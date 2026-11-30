package cl.lunaypapel.inventario.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Unidades apartadas para un pedido. La referencia la genera pedidos-service. */
@Entity
@Table(name = "reservas")
@Getter
@Setter
@NoArgsConstructor
public class Reserva {

    @Id
    @Column(length = 36)
    private String referencia;

    @Column(name = "producto_id", nullable = false, length = 60)
    private String productoId;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "actualizada_en", nullable = false)
    private Instant actualizadaEn = Instant.now();
}
