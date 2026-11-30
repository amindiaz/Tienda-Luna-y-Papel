package cl.lunaypapel.pedidos.web;

import cl.lunaypapel.comun.documentacion.ConfiguracionOpenApi;
import cl.lunaypapel.comun.seguridad.UsuarioToken;
import cl.lunaypapel.pedidos.dto.CambioPedidoSolicitud;
import cl.lunaypapel.pedidos.dto.EstadoSolicitud;
import cl.lunaypapel.pedidos.dto.PedidoRespuesta;
import cl.lunaypapel.pedidos.dto.PedidoSolicitud;
import cl.lunaypapel.pedidos.modelo.EstadoPedido;
import cl.lunaypapel.pedidos.servicio.PedidoServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "CRUD de pedidos y cambio de estado")
@SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
public class PedidoControlador {

    private final PedidoServicio servicio;

    public PedidoControlador(PedidoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar todos los pedidos (ADMIN, VENDEDOR). Filtro opcional por estado")
    public List<PedidoRespuesta> listar(@RequestParam(required = false) EstadoPedido estado) {
        return servicio.listar(estado);
    }

    @GetMapping("/mios")
    @Operation(summary = "Listar mis pedidos")
    public List<PedidoRespuesta> propios(@AuthenticationPrincipal Jwt jwt) {
        return servicio.propios(UsuarioToken.de(jwt));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un pedido (su dueño o el personal)")
    public PedidoRespuesta obtener(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return servicio.obtener(id, UsuarioToken.de(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un pedido: calcula el total y reserva stock")
    public PedidoRespuesta crear(@Valid @RequestBody PedidoSolicitud datos, @AuthenticationPrincipal Jwt jwt) {
        return servicio.crear(datos, UsuarioToken.de(jwt));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar contacto, cantidad o comentario")
    public PedidoRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody CambioPedidoSolicitud datos,
                                      @AuthenticationPrincipal Jwt jwt) {
        return servicio.actualizar(id, datos, UsuarioToken.de(jwt));
    }

    @PatchMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar un pedido y devolver el stock")
    public PedidoRespuesta cancelar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return servicio.cancelar(id, UsuarioToken.de(jwt));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Avanzar el estado de un pedido (ADMIN, VENDEDOR)")
    public PedidoRespuesta estado(@PathVariable Long id, @Valid @RequestBody EstadoSolicitud datos) {
        return servicio.cambiarEstado(id, datos.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un pedido (ADMIN)")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
