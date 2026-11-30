package cl.lunaypapel.inventario.repositorio;

import cl.lunaypapel.inventario.modelo.Movimiento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepositorio extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findTop50ByProductoIdOrderByIdDesc(String productoId);
}
