package cl.lunaypapel.auth.web;

import cl.lunaypapel.auth.dto.LoginSolicitud;
import cl.lunaypapel.auth.dto.RefrescoSolicitud;
import cl.lunaypapel.auth.dto.RegistroSolicitud;
import cl.lunaypapel.auth.dto.TokensRespuesta;
import cl.lunaypapel.auth.dto.UsuarioRespuesta;
import cl.lunaypapel.auth.servicio.AuthServicio;
import cl.lunaypapel.auth.servicio.TokenServicio;
import cl.lunaypapel.comun.documentacion.ConfiguracionOpenApi;
import cl.lunaypapel.comun.seguridad.UsuarioToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Registro, inicio y cierre de sesión, y renovación de tokens")
public class AuthControlador {

    private final AuthServicio auth;
    private final TokenServicio tokens;

    public AuthControlador(AuthServicio auth, TokenServicio tokens) {
        this.auth = auth;
        this.tokens = tokens;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una cuenta de cliente (público)")
    public TokensRespuesta registrar(@Valid @RequestBody RegistroSolicitud datos) {
        return auth.registrar(datos);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión (público). Devuelve token de acceso y de renovación")
    public TokensRespuesta login(@Valid @RequestBody LoginSolicitud datos) {
        return auth.iniciarSesion(datos);
    }

    @PostMapping("/refrescar")
    @Operation(summary = "Cambiar el token de renovación por un par nuevo")
    public TokensRespuesta refrescar(@Valid @RequestBody RefrescoSolicitud datos) {
        return tokens.renovar(datos.tokenRefresco());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cerrar sesión: revoca el token de renovación")
    public void logout(@Valid @RequestBody RefrescoSolicitud datos) {
        tokens.cerrar(datos.tokenRefresco());
    }

    @GetMapping("/yo")
    @Operation(summary = "Datos y rol del usuario del token")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public UsuarioRespuesta yo(@AuthenticationPrincipal Jwt jwt) {
        return auth.actual(UsuarioToken.de(jwt).id());
    }
}
