package cl.lunaypapel.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginSolicitud(
        @NotBlank(message = "Escribe tu correo") @Size(max = 120, message = "El correo es demasiado largo")
        String correo,
        @NotBlank(message = "Escribe tu contraseña") @Size(max = 72, message = "La contraseña es demasiado larga")
        String clave) {
}
