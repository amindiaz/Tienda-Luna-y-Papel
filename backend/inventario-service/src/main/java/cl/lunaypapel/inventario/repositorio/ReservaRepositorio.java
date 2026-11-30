package cl.lunaypapel.inventario.repositorio;

import cl.lunaypapel.inventario.modelo.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepositorio extends JpaRepository<Reserva, String> {
}
