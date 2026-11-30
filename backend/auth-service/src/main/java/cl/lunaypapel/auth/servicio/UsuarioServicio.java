package cl.lunaypapel.auth.servicio;

import cl.lunaypapel.auth.dto.UsuarioRespuesta;
import cl.lunaypapel.auth.dto.UsuarioSolicitud;
import cl.lunaypapel.auth.modelo.Rol;
import cl.lunaypapel.auth.modelo.Usuario;
import cl.lunaypapel.auth.repositorio.TokenRefrescoRepositorio;
import cl.lunaypapel.auth.repositorio.UsuarioRepositorio;
import cl.lunaypapel.comun.errores.ConflictoException;
import cl.lunaypapel.comun.errores.NoEncontradoException;
import cl.lunaypapel.comun.errores.SolicitudInvalidaException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioServicio {

    private final UsuarioRepositorio usuarios;
    private final TokenRefrescoRepositorio tokens;
    private final PasswordEncoder claves;

    public UsuarioServicio(UsuarioRepositorio usuarios, TokenRefrescoRepositorio tokens, PasswordEncoder claves) {
        this.usuarios = usuarios;
        this.tokens = tokens;
        this.claves = claves;
    }

    public static String normalizar(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public List<UsuarioRespuesta> listar() {
        return usuarios.findAll(Sort.by("id")).stream().map(UsuarioRespuesta::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioRespuesta obtener(Long id) {
        return UsuarioRespuesta.de(buscar(id));
    }

    public UsuarioRespuesta crear(UsuarioSolicitud datos) {
        if (datos.clave() == null || datos.clave().isBlank()) {
            throw new SolicitudInvalidaException("Escribe una contraseña para el usuario nuevo");
        }
        Usuario usuario = crearUsuario(datos.nombre(), datos.correo(), datos.clave(), datos.rol());
        usuario.setActivo(datos.activo() == null || datos.activo());
        return UsuarioRespuesta.de(usuario);
    }

    public Usuario crearUsuario(String nombre, String correo, String clave, Rol rol) {
        String correoNormalizado = normalizar(correo);
        if (usuarios.existsByCorreo(correoNormalizado)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre.trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setClaveHash(cifrar(clave));
        usuario.setRol(rol);
        return usuarios.save(usuario);
    }

    public UsuarioRespuesta actualizar(Long id, UsuarioSolicitud datos, Long idAdmin) {
        Usuario usuario = buscar(id);
        String correo = normalizar(datos.correo());
        boolean activo = datos.activo() == null ? usuario.isActivo() : datos.activo();

        if (id.equals(idAdmin) && (datos.rol() != Rol.ADMIN || !activo)) {
            throw new ConflictoException("No puedes quitarte el rol ADMIN ni desactivar tu propia cuenta");
        }
        if (!correo.equals(usuario.getCorreo()) && usuarios.existsByCorreo(correo)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }
        boolean cambiaClave = datos.clave() != null && !datos.clave().isBlank();
        boolean cerrarSesiones = cambiaClave || !activo || datos.rol() != usuario.getRol();

        usuario.setNombre(datos.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(datos.rol());
        usuario.setActivo(activo);
        if (cambiaClave) {
            usuario.setClaveHash(cifrar(datos.clave()));
            usuario.setIntentosFallidos(0);
            usuario.setBloqueadoHasta(null);
        }
        if (cerrarSesiones) {
            tokens.revocarTodos(id, Instant.now());
        }
        return UsuarioRespuesta.de(usuario);
    }

    public void eliminar(Long id, Long idAdmin) {
        if (id.equals(idAdmin)) {
            throw new ConflictoException("No puedes eliminar tu propia cuenta");
        }
        Usuario usuario = buscar(id);
        tokens.borrarDeUsuario(id);
        usuarios.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new NoEncontradoException("No existe ese usuario"));
    }

    private String cifrar(String clave) {
        // BCrypt solo usa los primeros 72 bytes.
        if (clave.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new SolicitudInvalidaException("La contraseña es demasiado larga");
        }
        return claves.encode(clave);
    }
}
