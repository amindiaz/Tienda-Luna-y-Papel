package cl.lunaypapel.contacto.repositorio;

import cl.lunaypapel.contacto.modelo.EstadoMensaje;
import cl.lunaypapel.contacto.modelo.Mensaje;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensajeRepositorio extends JpaRepository<Mensaje, Long> {
    List<Mensaje> findAllByOrderByIdDesc();

    List<Mensaje> findByEstadoOrderByIdDesc(EstadoMensaje estado);
}
