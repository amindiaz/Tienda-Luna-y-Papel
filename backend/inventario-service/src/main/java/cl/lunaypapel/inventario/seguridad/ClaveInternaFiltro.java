package cl.lunaypapel.inventario.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Autentica a otros microservicios que envían el encabezado X-Clave-Interna correcto. */
class ClaveInternaFiltro extends OncePerRequestFilter {

    private final byte[] clave;

    ClaveInternaFiltro(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalStateException("Falta CLAVE_INTERNA");
        }
        this.clave = clave.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest solicitud, HttpServletResponse respuesta,
                                    FilterChain cadena) throws ServletException, IOException {
        String recibida = solicitud.getHeader("X-Clave-Interna");
        if (recibida != null && MessageDigest.isEqual(clave, recibida.getBytes(StandardCharsets.UTF_8))) {
            var autenticacion = new UsernamePasswordAuthenticationToken("microservicio", null,
                    List.of(new SimpleGrantedAuthority("ROLE_SERVICIO")));
            var contexto = SecurityContextHolder.createEmptyContext();
            contexto.setAuthentication(autenticacion);
            SecurityContextHolder.setContext(contexto);
        }
        cadena.doFilter(solicitud, respuesta);
    }
}
