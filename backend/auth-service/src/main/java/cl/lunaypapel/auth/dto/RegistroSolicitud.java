package cl.lunaypapel.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroSolicitud(
        @NotBlank(message = "Escribe tu nombre")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
        String nombre,

        @NotBlank(message = "Escribe tu correo")
        @Email(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "El correo no es válido")
        @Size(max = 120, message = "El correo es demasiado largo")
        String correo,

        @NotBlank(message = "Escribe una contraseña")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "La contraseña debe tener entre 8 y 72 caracteres, con letras y números")
        String clave) {
}
