package cl.lunaypapel.auth.seguridad;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.ParseException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Los tokens se firman con RS256: solo auth-service tiene la llave privada. Los otros servicios
 * verifican la firma con la llave pública que se publica en /.well-known/jwks.json.
 */
@Configuration
public class ConfiguracionLlaves {

    @Bean
    RSAKey llaveRsa(@Value("${app.jwt.archivo-llave:}") String archivo)
            throws IOException, JOSEException, ParseException {
        if (archivo.isBlank()) {
            return generar();
        }
        Path ruta = Path.of(archivo);
        if (Files.exists(ruta)) {
            return RSAKey.parse(Files.readString(ruta));
        }
        RSAKey nueva = generar();
        if (ruta.getParent() != null) {
            Files.createDirectories(ruta.getParent());
        }
        // El archivo está en .gitignore: la llave privada nunca se sube al repositorio.
        Files.writeString(ruta, nueva.toJSONString());
        return nueva;
    }

    private RSAKey generar() throws JOSEException {
        return new RSAKeyGenerator(2048).keyID(UUID.randomUUID().toString()).generate();
    }

    @Bean
    JwtEncoder codificador(RSAKey llave) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(llave)));
    }

    @Bean
    JwtDecoder decodificador(RSAKey llave, @Value("${app.jwt.emisor}") String emisor) throws JOSEException {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder.withPublicKey(llave.toRSAPublicKey()).build();
        decodificador.setJwtValidator(JwtValidators.createDefaultWithIssuer(emisor));
        return decodificador;
    }

    @Bean
    PasswordEncoder codificadorClaves() {
        return new BCryptPasswordEncoder();
    }
}
