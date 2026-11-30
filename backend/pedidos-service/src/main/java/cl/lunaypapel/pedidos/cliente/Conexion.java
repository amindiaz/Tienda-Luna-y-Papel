package cl.lunaypapel.pedidos.cliente;

import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

/** Tiempos límite para que un servicio caído no deje colgadas las peticiones. */
final class Conexion {

    private Conexion() {
    }

    static SimpleClientHttpRequestFactory conTiempoLimite() {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(2));
        fabrica.setReadTimeout(Duration.ofSeconds(5));
        return fabrica;
    }
}
