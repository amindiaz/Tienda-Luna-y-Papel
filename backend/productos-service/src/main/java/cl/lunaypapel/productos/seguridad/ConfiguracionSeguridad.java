package cl.lunaypapel.productos.seguridad;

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
                        // El catálogo es público; cambiarlo es solo para ADMIN.
                        .requestMatchers(HttpMethod.GET, "/api/productos/**", "/api/categorias/**").permitAll()
                        .requestMatchers("/api/productos/**", "/api/categorias/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .build();
    }
}
