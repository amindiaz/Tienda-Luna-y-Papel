package cl.lunaypapel.inventario.web;

import cl.lunaypapel.comun.documentacion.ConfiguracionOpenApi;
import cl.lunaypapel.inventario.dto.ReservaSolicitud;
import cl.lunaypapel.inventario.servicio.InventarioServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interno")
@Tag(name = "Interno", description = "Solo para otros microservicios (encabezado X-Clave-Interna)")
@SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA_INTERNO)
public class InternoControlador {

    private final InventarioServicio servicio;

    public InternoControlador(InventarioServicio servicio) {
        this.servicio = servicio;
    }

    @PutMapping("/reservas/{referencia}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Apartar unidades para un pedido (o cambiar la cantidad apartada)")
    public void reservar(@PathVariable UUID referencia, @Valid @RequestBody ReservaSolicitud datos) {
        servicio.reservar(referencia.toString(), datos.productoId(), datos.cantidad());
    }

    @DeleteMapping("/reservas/{referencia}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Devolver al stock las unidades de un pedido cancelado")
    public void liberar(@PathVariable UUID referencia) {
        servicio.liberar(referencia.toString());
    }

    @DeleteMapping("/stock/{productoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Borrar el stock de un producto eliminado del catálogo")
    public void eliminarStock(@PathVariable String productoId) {
        servicio.eliminarSiExiste(productoId);
    }
}
