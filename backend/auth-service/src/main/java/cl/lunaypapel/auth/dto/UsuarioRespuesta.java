package cl.lunaypapel.auth.dto;

import cl.lunaypapel.auth.modelo.Rol;
import cl.lunaypapel.auth.modelo.Usuario;

public record UsuarioRespuesta(Long id, String nombre, String correo, Rol rol, boolean activo) {
    public static UsuarioRespuesta de(Usuario u) {
        return new UsuarioRespuesta(u.getId(), u.getNombre(), u.getCorreo(), u.getRol(), u.isActivo());
    }
}
