package cl.lunaypapel.auth.servicio;

import cl.lunaypapel.auth.dto.TokensRespuesta;
import cl.lunaypapel.auth.dto.UsuarioRespuesta;
import cl.lunaypapel.auth.modelo.TokenRefresco;
import cl.lunaypapel.auth.modelo.Usuario;
import cl.lunaypapel.auth.repositorio.TokenRefrescoRepositorio;
import cl.lunaypapel.comun.errores.NoAutorizadoException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Genera, renueva (con rotación) y revoca los tokens. */
@Service
public class TokenServicio {

    private final JwtEncoder codificador;
    private final TokenRefrescoRepositorio tokens;
    private final SecureRandom azar = new SecureRandom();
    private final String emisor;
    private final Duration duracionAcceso;
    private final Duration duracionRefresco;
    private final Duration gracia;

    public TokenServicio(JwtEncoder codificador, TokenRefrescoRepositorio tokens,
                         @Value("${app.jwt.emisor}") String emisor,
                         @Value("${app.jwt.minutos}") long minutos,
                         @Value("${app.jwt.refresco-dias}") long dias,
                         @Value("${app.jwt.gracia-segundos}") long graciaSegundos) {
        this.codificador = codificador;
        this.tokens = tokens;
        this.emisor = emisor;
        this.duracionAcceso = Duration.ofMinutes(minutos);
        this.duracionRefresco = Duration.ofDays(dias);
        this.gracia = Duration.ofSeconds(graciaSegundos);
    }

    @Transactional
    public TokensRespuesta emitir(Usuario usuario) {
        byte[] bytes = new byte[32];
        azar.nextBytes(bytes);
        String refresco = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        TokenRefresco registro = new TokenRefresco();
        registro.setUsuario(usuario);
        registro.setHash(hash(refresco));
        registro.setExpiraEn(Instant.now().plus(duracionRefresco));
        tokens.save(registro);

        return new TokensRespuesta(crearAcceso(usuario), duracionAcceso.toSeconds(),
                refresco, duracionRefresco.toSeconds(), UsuarioRespuesta.de(usuario));
    }

    /**
     * Cada token de renovación sirve una vez. Si se presenta uno ya cambiado (fuera de unos segundos
     * de gracia para peticiones simultáneas) se asume robo y se cierran todas las sesiones del usuario.
     */
    @Transactional(noRollbackFor = NoAutorizadoException.class)
    public TokensRespuesta renovar(String refresco) {
        Instant ahora = Instant.now();
        TokenRefresco actual = tokens.findByHash(hash(refresco)).orElseThrow(this::rechazo);
        Usuario usuario = actual.getUsuario();

        if (actual.getExpiraEn().isBefore(ahora) || !usuario.isActivo()) {
            throw rechazo();
        }
        if (actual.getRevocadoEn() != null) {
            if (!actual.isRotado()) {
                throw rechazo();
            }
            if (actual.getRevocadoEn().plus(gracia).isBefore(ahora)) {
                tokens.revocarTodos(usuario.getId(), ahora);
                throw rechazo();
            }
        } else {
            actual.setRevocadoEn(ahora);
            actual.setRotado(true);
        }
        return emitir(usuario);
    }

    @Transactional
    public void cerrar(String refresco) {
        tokens.findByHash(hash(refresco)).ifPresent(token -> {
            token.setRevocadoEn(Instant.now());
            token.setRotado(false);
        });
    }

    private String crearAcceso(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject(usuario.getCorreo())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracionAcceso))
                .id(UUID.randomUUID().toString())
                .claim("uid", usuario.getId())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().name())
                .build();
        JwsHeader encabezado = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return codificador.encode(JwtEncoderParameters.from(encabezado, datos)).getTokenValue();
    }

    private NoAutorizadoException rechazo() {
        return new NoAutorizadoException("La sesión venció. Inicia sesión de nuevo");
    }

    static String hash(String texto) {
        try {
            byte[] resumen = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
