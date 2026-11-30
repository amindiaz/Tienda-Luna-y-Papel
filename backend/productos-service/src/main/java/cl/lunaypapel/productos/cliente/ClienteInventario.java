package cl.lunaypapel.productos.cliente;

import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ClienteInventario {

    private static final Logger registro = LoggerFactory.getLogger(ClienteInventario.class);

    private final RestClient http;

    public ClienteInventario(@Value("${app.url-inventario}") String url,
                             @Value("${app.clave-interna}") String clave) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(2));
        fabrica.setReadTimeout(Duration.ofSeconds(4));
        this.http = RestClient.builder()
                .baseUrl(url)
                .requestFactory(fabrica)
                .defaultHeader("X-Clave-Interna", clave)
                .build();
    }

    /** Avisa que un producto se eliminó. Si inventario está apagado, el producto se elimina igual. */
    public void eliminarStock(String productoId) {
        try {
            http.delete().uri("/api/interno/stock/{id}", productoId).retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            registro.warn("No se pudo borrar el stock de {}: {}", productoId, e.getMessage());
        }
    }
}
