package cl.lunaypapel.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefrescoSolicitud(@NotBlank(message = "Falta el token de renovación") String tokenRefresco) {
}
