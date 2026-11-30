package cl.lunaypapel.inventario.seguridad;

import cl.lunaypapel.comun.seguridad.SeguridadComun;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

@Configuration
public class ConfiguracionSeguridad {

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, SeguridadComun comun,
                                @Value("${app.clave-interna}") String claveInterna) throws Exception {
        return comun.aplicar(http)
                .addFilterBefore(new ClaveInternaFiltro(claveInterna), AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests(r -> r
                        .requestMatchers(SeguridadComun.RUTAS_DOCUMENTACION).permitAll()
                        .requestMatchers("/api/interno/**").hasRole("SERVICIO")
                        .requestMatchers(HttpMethod.DELETE, "/api/inventario/**").hasRole("ADMIN")
                        .requestMatchers("/api/inventario/**").hasAnyRole("ADMIN", "VENDEDOR")
                        .anyRequest().denyAll())
                .build();
    }
}
