package cl.lunaypapel.contacto.seguridad;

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
                        .requestMatchers(HttpMethod.POST, "/api/mensajes").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/mensajes/**").hasRole("ADMIN")
                        .requestMatchers("/api/mensajes/**").hasAnyRole("ADMIN", "VENDEDOR")
                        .anyRequest().denyAll())
                .build();
    }
}
