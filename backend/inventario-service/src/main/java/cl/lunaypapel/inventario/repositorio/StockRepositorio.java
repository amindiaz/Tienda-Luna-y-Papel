package cl.lunaypapel.inventario.repositorio;

import cl.lunaypapel.inventario.modelo.Stock;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockRepositorio extends JpaRepository<Stock, String> {

    /** Bloquea la fila para que dos pedidos simultáneos no vendan la misma unidad. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Stock s where s.productoId = :id")
    Optional<Stock> bloquear(@Param("id") String productoId);
}
