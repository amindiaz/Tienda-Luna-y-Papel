package cl.lunaypapel.inventario.web;

import cl.lunaypapel.comun.documentacion.ConfiguracionOpenApi;
import cl.lunaypapel.comun.seguridad.UsuarioToken;
import cl.lunaypapel.inventario.dto.AjusteSolicitud;
import cl.lunaypapel.inventario.dto.MovimientoRespuesta;
import cl.lunaypapel.inventario.dto.StockRespuesta;
import cl.lunaypapel.inventario.dto.StockSolicitud;
import cl.lunaypapel.inventario.servicio.InventarioServicio;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "CRUD de stock (ADMIN y VENDEDOR; eliminar solo ADMIN)")
@SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
public class InventarioControlador {

    private final InventarioServicio servicio;

    public InventarioControlador(InventarioServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar el stock de todos los productos")
    public List<StockRespuesta> listar() {
        return servicio.listar();
    }

    @GetMapping("/{productoId}")
    @Operation(summary = "Ver el stock de un producto")
    public StockRespuesta obtener(@PathVariable String productoId) {
        return servicio.obtener(productoId);
    }

    @GetMapping("/{productoId}/movimientos")
    @Operation(summary = "Últimos 50 movimientos de un producto")
    public List<MovimientoRespuesta> movimientos(@PathVariable String productoId) {
        return servicio.historial(productoId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear el registro de stock de un producto")
    public StockRespuesta crear(@Valid @RequestBody StockSolicitud datos, @AuthenticationPrincipal Jwt jwt) {
        return servicio.crear(datos.productoId(), datos.cantidad(), datos.stockMinimo(),
                UsuarioToken.de(jwt).correo());
    }

    @PutMapping("/{productoId}")
    @Operation(summary = "Ajustar cantidad y stock mínimo")
    public StockRespuesta ajustar(@PathVariable String productoId, @Valid @RequestBody AjusteSolicitud datos,
                                  @AuthenticationPrincipal Jwt jwt) {
        return servicio.ajustar(productoId, datos.cantidad(), datos.stockMinimo(), UsuarioToken.de(jwt).correo());
    }

    @DeleteMapping("/{productoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar el registro de stock (ADMIN)")
    public void eliminar(@PathVariable String productoId) {
        servicio.eliminar(productoId);
    }
}
