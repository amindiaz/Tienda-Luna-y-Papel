package cl.lunaypapel.inventario.servicio;

import cl.lunaypapel.inventario.repositorio.MovimientoRepositorio;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Stock de partida para el catálogo original, solo la primera vez. */
@Component
@ConditionalOnProperty(name = "app.stock-inicial", havingValue = "true")
public class DatosIniciales implements CommandLineRunner {

    private final MovimientoRepositorio movimientos;
    private final InventarioServicio servicio;

    public DatosIniciales(MovimientoRepositorio movimientos, InventarioServicio servicio) {
        this.movimientos = movimientos;
        this.servicio = servicio;
    }

    @Override
    public void run(String... args) {
        if (movimientos.count() > 0) {
            return;
        }
        List.of("cuaderno-punteado", "set-destacadores", "planificador-semanal", "estuche-tela")
                .forEach(id -> servicio.crear(id, 25, 5, "carga inicial"));
    }
}
