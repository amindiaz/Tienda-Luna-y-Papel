package cl.lunaypapel.inventario.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReservaSolicitud(
        @NotBlank(message = "Indica el producto") String productoId,
        @NotNull(message = "Indica la cantidad")
        @Min(value = 1, message = "La cantidad mínima es 1")
        @Max(value = 10, message = "La cantidad máxima es 10")
        Integer cantidad) {
}
