package cl.lunaypapel.contacto.servicio;

import cl.lunaypapel.comun.errores.NoEncontradoException;
import cl.lunaypapel.contacto.dto.MensajeRespuesta;
import cl.lunaypapel.contacto.dto.MensajeSolicitud;
import cl.lunaypapel.contacto.dto.SeguimientoSolicitud;
import cl.lunaypapel.contacto.modelo.EstadoMensaje;
import cl.lunaypapel.contacto.modelo.Mensaje;
import cl.lunaypapel.contacto.repositorio.MensajeRepositorio;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MensajeServicio {

    private final MensajeRepositorio mensajes;

    public MensajeServicio(MensajeRepositorio mensajes) {
        this.mensajes = mensajes;
    }

    @Transactional(readOnly = true)
    public List<MensajeRespuesta> listar(EstadoMensaje estado) {
        List<Mensaje> lista = estado == null ? mensajes.findAllByOrderByIdDesc()
                : mensajes.findByEstadoOrderByIdDesc(estado);
        return lista.stream().map(MensajeRespuesta::de).toList();
    }

    @Transactional(readOnly = true)
    public MensajeRespuesta obtener(Long id) {
        return MensajeRespuesta.de(buscar(id));
    }

    public Long crear(MensajeSolicitud datos) {
        Mensaje mensaje = new Mensaje();
        mensaje.setNombre(datos.nombre().trim());
        mensaje.setCorreo(datos.correo().trim());
        mensaje.setAsunto(datos.asunto().trim());
        mensaje.setTexto(datos.texto().trim());
        return mensajes.save(mensaje).getId();
    }

    public MensajeRespuesta actualizar(Long id, SeguimientoSolicitud datos) {
        Mensaje mensaje = buscar(id);
        mensaje.setEstado(datos.estado());
        mensaje.setNota(datos.nota() == null || datos.nota().isBlank() ? null : datos.nota().trim());
        mensaje.setActualizadoEn(Instant.now());
        return MensajeRespuesta.de(mensaje);
    }

    public void eliminar(Long id) {
        mensajes.delete(buscar(id));
    }

    private Mensaje buscar(Long id) {
        return mensajes.findById(id).orElseThrow(() -> new NoEncontradoException("No existe ese mensaje"));
    }
}
