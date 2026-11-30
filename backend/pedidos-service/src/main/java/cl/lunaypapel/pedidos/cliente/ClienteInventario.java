package cl.lunaypapel.pedidos.cliente;

import cl.lunaypapel.comun.errores.ConflictoException;
import cl.lunaypapel.comun.errores.RespuestaError;
import cl.lunaypapel.comun.errores.ServicioNoDisponibleException;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ClienteInventario {

    private final RestClient http;

    public ClienteInventario(@Value("${app.url-inventario}") String url,
                             @Value("${app.clave-interna}") String clave) {
        this.http = RestClient.builder()
                .baseUrl(url)
                .requestFactory(Conexion.conTiempoLimite())
                .defaultHeader("X-Clave-Interna", clave)
                .build();
    }

    public void reservar(String referencia, String productoId, int cantidad) {
        try {
            http.put().uri("/api/interno/reservas/{r}", referencia)
                    .body(Map.of("productoId", productoId, "cantidad", cantidad))
                    .retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.Conflict e) {
            RespuestaError error = e.getResponseBodyAs(RespuestaError.class);
            throw new ConflictoException(error == null ? "Stock insuficiente" : error.mensaje());
        } catch (RestClientException e) {
            throw noDisponible();
        }
    }

    public void liberar(String referencia) {
        try {
            http.delete().uri("/api/interno/reservas/{r}", referencia).retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            throw noDisponible();
        }
    }

    private ServicioNoDisponibleException noDisponible() {
        return new ServicioNoDisponibleException("El inventario no está disponible. Intenta más tarde");
    }
}
