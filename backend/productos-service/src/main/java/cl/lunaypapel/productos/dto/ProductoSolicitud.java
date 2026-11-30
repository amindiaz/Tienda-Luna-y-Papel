package cl.lunaypapel.productos.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductoSolicitud(
        @NotBlank(message = "Escribe el nombre")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
        String nombre,

        @NotBlank(message = "Escribe la categoría")
        @Size(min = 3, max = 30, message = "La categoría debe tener entre 3 y 30 caracteres")
        String categoria,

        @NotBlank(message = "Escribe la descripción")
        @Size(min = 5, max = 120, message = "La descripción debe tener entre 5 y 120 caracteres")
        String descripcion,

        @NotNull(message = "Escribe el precio")
        @Min(value = 1, message = "El precio mínimo es 1")
        @Max(value = 1_000_000, message = "El precio máximo es 1.000.000")
        Integer precio) {
}
