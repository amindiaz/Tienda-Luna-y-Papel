package cl.lunaypapel.pedidos.cliente;

import cl.lunaypapel.comun.errores.ServicioNoDisponibleException;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ClienteProductos {

    public record ProductoCatalogo(String id, String nombre, int precio) {
    }

    private final RestClient http;

    public ClienteProductos(@Value("${app.url-productos}") String url) {
        this.http = RestClient.builder().baseUrl(url).requestFactory(Conexion.conTiempoLimite()).build();
    }

    public Optional<ProductoCatalogo> buscar(String id) {
        try {
            return Optional.ofNullable(http.get().uri("/api/productos/{id}", id)
                    .retrieve().body(ProductoCatalogo.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException("El catálogo no está disponible. Intenta más tarde");
        }
    }
}
