package cl.lunaypapel.pedidos.seguridad;

import cl.lunaypapel.comun.seguridad.SeguridadComun;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ConfiguracionSeguridad {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, SeguridadComun comun) throws Exception {
        return comun.aplicar(http)
                .authorizeHttpRequests(r -> r
                        .requestMatchers(SeguridadComun.RUTAS_DOCUMENTACION).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/pedidos").hasAnyRole("ADMIN", "VENDEDOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/pedidos/*/estado").hasAnyRole("ADMIN", "VENDEDOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/pedidos/**").hasRole("ADMIN")
                        // El resto lo puede usar cualquier usuario con sesión; el servicio revisa que sea el dueño.
                        .requestMatchers("/api/pedidos/**").hasAnyRole("ADMIN", "VENDEDOR", "CLIENTE")
                        .anyRequest().denyAll())
                .build();
    }
}
