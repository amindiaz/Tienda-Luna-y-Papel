package cl.lunaypapel.comun.seguridad;

import org.springframework.security.oauth2.jwt.Jwt;

/** Datos del usuario autenticado, leídos desde un JWT ya verificado. */
public record UsuarioToken(Long id, String correo, String nombre, String rol) {

    public static UsuarioToken de(Jwt jwt) {
        Number id = jwt.getClaim("uid");
        return new UsuarioToken(id.longValue(), jwt.getSubject(),
                jwt.getClaimAsString("nombre"), jwt.getClaimAsString("rol"));
    }

    public boolean esPersonal() {
        return "ADMIN".equals(rol) || "VENDEDOR".equals(rol);
    }
}
