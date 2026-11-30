package cl.lunaypapel.pedidos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** No incluye precio ni total: los calcula el servidor. */
public record PedidoSolicitud(
        @NotBlank(message = "Escribe tu nombre")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
        String nombre,

        @NotBlank(message = "Escribe tu correo")
        @Email(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$", message = "El correo no es válido")
        @Size(max = 120, message = "El correo es demasiado largo")
        String correo,

        @NotBlank(message = "Selecciona un producto")
        String productoId,

        @NotNull(message = "Escribe la cantidad")
        @Min(value = 1, message = "La cantidad mínima es 1")
        @Max(value = 10, message = "La cantidad máxima es 10")
        Integer cantidad,

        @Size(max = 300, message = "El comentario admite hasta 300 caracteres")
        String comentario) {
}
