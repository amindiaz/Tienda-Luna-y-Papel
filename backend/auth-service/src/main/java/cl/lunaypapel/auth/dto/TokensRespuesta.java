package cl.lunaypapel.auth.dto;

public record TokensRespuesta(
        String tokenAcceso,
        long expiraEnSegundos,
        String tokenRefresco,
        long refrescoExpiraEnSegundos,
        UsuarioRespuesta usuario) {
}
