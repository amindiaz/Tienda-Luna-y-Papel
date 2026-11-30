package cl.lunaypapel.contacto.dto;

import cl.lunaypapel.contacto.modelo.EstadoMensaje;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SeguimientoSolicitud(
        @NotNull(message = "Indica el estado") EstadoMensaje estado,
        @Size(max = 500, message = "La nota admite hasta 500 caracteres") String nota) {
}
