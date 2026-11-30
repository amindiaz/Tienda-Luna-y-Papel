package cl.lunaypapel.productos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    /** Se arma con el nombre: "Cuaderno Punteado" queda como "cuaderno-punteado". */
    @Id
    @Column(length = 60)
    private String id;

    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(nullable = false, length = 120)
    private String descripcion;

    /** Pesos chilenos, sin decimales. */
    @Column(nullable = false)
    private int precio;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private Instant creadoEn = Instant.now();
}
