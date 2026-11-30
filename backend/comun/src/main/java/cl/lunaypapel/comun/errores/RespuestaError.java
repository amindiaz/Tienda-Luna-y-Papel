package cl.lunaypapel.comun.errores;

import java.util.Map;

/** Formato único de error que devuelven los cinco microservicios. */
public record RespuestaError(int estado, String mensaje, Map<String, String> campos) {
    public static RespuestaError de(int estado, String mensaje) {
        return new RespuestaError(estado, mensaje, Map.of());
    }
}
