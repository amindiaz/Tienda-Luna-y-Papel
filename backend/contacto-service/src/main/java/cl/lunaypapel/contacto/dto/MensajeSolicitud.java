package cl.lunaypapel.contacto.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MensajeSolicitud(
        @NotBlank(message = "Escribe tu nombre")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
        String nombre,

        @NotBlank(message = "Escribe tu correo")
        @Email(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "El correo no es válido")
        @Size(max = 120, message = "El correo es demasiado largo")
        String correo,

        @NotBlank(message = "Escribe el asunto")
        @Size(min = 3, max = 100, message = "El asunto debe tener entre 3 y 100 caracteres")
        String asunto,

        @NotBlank(message = "Escribe tu mensaje")
        @Size(min = 10, max = 1000, message = "El mensaje debe tener entre 10 y 1000 caracteres")
        String texto) {
}
