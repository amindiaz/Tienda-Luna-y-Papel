package cl.lunaypapel.auth.servicio;

import cl.lunaypapel.auth.dto.LoginSolicitud;
import cl.lunaypapel.auth.dto.RegistroSolicitud;
import cl.lunaypapel.auth.dto.TokensRespuesta;
import cl.lunaypapel.auth.dto.UsuarioRespuesta;
import cl.lunaypapel.auth.modelo.Rol;
import cl.lunaypapel.auth.modelo.Usuario;
import cl.lunaypapel.auth.repositorio.UsuarioRepositorio;
import cl.lunaypapel.comun.errores.NoAutorizadoException;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServicio {

    private static final String RECHAZO = "Correo o contraseña incorrectos, o cuenta bloqueada temporalmente";

    private final UsuarioRepositorio usuarios;
    private final UsuarioServicio usuarioServicio;
    private final TokenServicio tokenServicio;
    private final PasswordEncoder claves;
    private final int maximoIntentos;
    private final Duration bloqueo;
    private final String hashFicticio;

    public AuthServicio(UsuarioRepositorio usuarios, UsuarioServicio usuarioServicio,
                        TokenServicio tokenServicio, PasswordEncoder claves,
                        @Value("${app.intentos.maximo}") int maximoIntentos,
                        @Value("${app.intentos.bloqueo-minutos}") long bloqueoMinutos) {
        this.usuarios = usuarios;
        this.usuarioServicio = usuarioServicio;
        this.tokenServicio = tokenServicio;
        this.claves = claves;
        this.maximoIntentos = maximoIntentos;
        this.bloqueo = Duration.ofMinutes(bloqueoMinutos);
        this.hashFicticio = claves.encode("sin-usuario");
    }

    /** El registro público siempre crea un CLIENTE: nadie puede darse otro rol. */
    @Transactional
    public TokensRespuesta registrar(RegistroSolicitud datos) {
        Usuario nuevo = usuarioServicio.crearUsuario(datos.nombre(), datos.correo(), datos.clave(), Rol.CLIENTE);
        return tokenServicio.emitir(nuevo);
    }

    @Transactional(noRollbackFor = NoAutorizadoException.class)
    public TokensRespuesta iniciarSesion(LoginSolicitud datos) {
        Usuario usuario = usuarios.findByCorreo(UsuarioServicio.normalizar(datos.correo())).orElse(null);
        if (usuario == null) {
            // Se compara igual para que la respuesta tarde lo mismo exista o no el correo.
            claves.matches(datos.clave(), hashFicticio);
            throw new NoAutorizadoException(RECHAZO);
        }
        Instant ahora = Instant.now();
        boolean bloqueado = usuario.getBloqueadoHasta() != null && usuario.getBloqueadoHasta().isAfter(ahora);
        if (bloqueado || !usuario.isActivo()) {
            throw new NoAutorizadoException(RECHAZO);
        }
        if (!claves.matches(datos.clave(), usuario.getClaveHash())) {
            usuario.setIntentosFallidos(usuario.getIntentosFallidos() + 1);
            if (usuario.getIntentosFallidos() >= maximoIntentos) {
                usuario.setBloqueadoHasta(ahora.plus(bloqueo));
                usuario.setIntentosFallidos(0);
            }
            throw new NoAutorizadoException(RECHAZO);
        }
        usuario.setIntentosFallidos(0);
        usuario.setBloqueadoHasta(null);
        return tokenServicio.emitir(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioRespuesta actual(Long id) {
        return usuarios.findById(id)
                .filter(Usuario::isActivo)
                .map(UsuarioRespuesta::de)
                .orElseThrow(() -> new NoAutorizadoException("La cuenta ya no está activa"));
    }
}
