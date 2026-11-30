package cl.lunaypapel.contacto.dto;

import cl.lunaypapel.contacto.modelo.EstadoMensaje;
import cl.lunaypapel.contacto.modelo.Mensaje;
import java.time.Instant;

public record MensajeRespuesta(Long id, String nombre, String correo, String asunto, String texto,
                               EstadoMensaje estado, String nota, Instant creadoEn) {
    public static MensajeRespuesta de(Mensaje m) {
        return new MensajeRespuesta(m.getId(), m.getNombre(), m.getCorreo(), m.getAsunto(), m.getTexto(),
                m.getEstado(), m.getNota(), m.getCreadoEn());
    }
}
