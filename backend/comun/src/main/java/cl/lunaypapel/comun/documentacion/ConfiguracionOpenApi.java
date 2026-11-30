package cl.lunaypapel.comun.documentacion;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger UI en /swagger-ui.html, con el botón "Authorize" para pegar el token. */
@Configuration
public class ConfiguracionOpenApi {

    public static final String ESQUEMA = "bearer-jwt";
    public static final String ESQUEMA_INTERNO = "clave-interna";

    @Bean
    OpenAPI documentacion(@Value("${spring.application.name}") String servicio,
                          @Value("${app.descripcion}") String descripcion) {
        return new OpenAPI()
                .info(new Info().title("Luna y Papel · " + servicio).version("1.0.0").description(descripcion))
                .components(new Components()
                        .addSecuritySchemes(ESQUEMA, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"))
                        .addSecuritySchemes(ESQUEMA_INTERNO, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER)
                                .name("X-Clave-Interna")));
    }
}
