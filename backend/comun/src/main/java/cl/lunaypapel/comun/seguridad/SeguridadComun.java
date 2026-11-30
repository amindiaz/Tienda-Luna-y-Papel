package cl.lunaypapel.comun.seguridad;

import cl.lunaypapel.comun.errores.RespuestaError;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.stereotype.Component;

/**
 * Seguridad que comparten los microservicios: sin sesión en el servidor, autenticación con
 * JWT (Bearer) y respuestas 401 / 403 en JSON. Cada servicio agrega sus reglas por ruta y rol.
 */
@Component
public class SeguridadComun {

    public static final String[] RUTAS_DOCUMENTACION = {
            "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/error"
    };

    private final ObjectMapper json;

    public SeguridadComun(ObjectMapper json) {
        this.json = json;
    }

    public HttpSecurity aplicar(HttpSecurity http) throws Exception {
        return http
                // La API no usa cookies: el token viaja en el encabezado Authorization, por eso no hay CSRF.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorRoles()))
                        .authenticationEntryPoint((req, res, e) ->
                                escribir(res, 401, "El token falta, no es válido o ya venció"))
                        .accessDeniedHandler((req, res, e) ->
                                escribir(res, 403, "Tu rol no tiene permiso para esta acción")))
                .exceptionHandling(x -> x
                        .authenticationEntryPoint((req, res, e) ->
                                escribir(res, 401, "Debes iniciar sesión"))
                        .accessDeniedHandler((req, res, e) ->
                                escribir(res, 403, "Tu rol no tiene permiso para esta acción")));
    }

    /** Convierte el claim "rol" del JWT en la autoridad ROLE_xxx que entiende Spring Security. */
    private JwtAuthenticationConverter convertidorRoles() {
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(jwt -> {
            String rol = jwt.getClaimAsString("rol");
            List<GrantedAuthority> autoridades = rol == null
                    ? List.of()
                    : List.of(new SimpleGrantedAuthority("ROLE_" + rol));
            return autoridades;
        });
        return convertidor;
    }

    private void escribir(HttpServletResponse res, int estado, String mensaje) throws IOException {
        res.setStatus(estado);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        json.writeValue(res.getWriter(), RespuestaError.de(estado, mensaje));
    }
}
