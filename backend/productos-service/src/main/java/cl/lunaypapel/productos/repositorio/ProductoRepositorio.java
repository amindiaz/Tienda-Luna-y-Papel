package cl.lunaypapel.productos.repositorio;

import cl.lunaypapel.productos.modelo.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepositorio extends JpaRepository<Producto, String> {
    List<Producto> findAllByOrderByCreadoEnAscIdAsc();

    List<Producto> findByCategoriaNombreOrderByCreadoEnAscIdAsc(String categoria);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, String id);

    boolean existsByCategoriaId(Long categoriaId);
}
