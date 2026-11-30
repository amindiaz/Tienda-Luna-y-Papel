package cl.lunaypapel.auth.web;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Llaves", description = "Llave pública para verificar los tokens")
public class LlavesControlador {

    private final RSAKey llave;

    public LlavesControlador(RSAKey llave) {
        this.llave = llave;
    }

    @GetMapping("/.well-known/jwks.json")
    @Operation(summary = "Llaves públicas (JWKS) que usan los demás microservicios")
    public Map<String, Object> jwks() {
        // toJSONObject() sobre el JWKSet publica solo la parte pública.
        return new JWKSet(llave).toJSONObject();
    }
}
