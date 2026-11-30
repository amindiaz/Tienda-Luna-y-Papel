package cl.lunaypapel.inventario.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AjusteSolicitud(
        @NotNull(message = "Escribe la cantidad")
        @Min(value = 0, message = "La cantidad no puede ser negativa")
        @Max(value = 100_000, message = "La cantidad máxima es 100.000")
        Integer cantidad,

        @NotNull(message = "Escribe el stock mínimo")
        @Min(value = 0, message = "El stock mínimo no puede ser negativo")
        @Max(value = 100_000, message = "El stock mínimo máximo es 100.000")
        Integer stockMinimo) {
}
