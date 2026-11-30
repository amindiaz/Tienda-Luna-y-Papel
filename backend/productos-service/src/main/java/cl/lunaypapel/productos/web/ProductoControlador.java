package cl.lunaypapel.productos.web;

import cl.lunaypapel.comun.documentacion.ConfiguracionOpenApi;
import cl.lunaypapel.productos.cliente.ClienteInventario;
import cl.lunaypapel.productos.dto.ProductoRespuesta;
import cl.lunaypapel.productos.dto.ProductoSolicitud;
import cl.lunaypapel.productos.servicio.ProductoServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "CRUD del catálogo")
public class ProductoControlador {

    private final ProductoServicio servicio;
    private final ClienteInventario inventario;

    public ProductoControlador(ProductoServicio servicio, ClienteInventario inventario) {
        this.servicio = servicio;
        this.inventario = inventario;
    }

    @GetMapping
    @Operation(summary = "Listar productos (público). Filtro opcional por categoría")
    public List<ProductoRespuesta> listar(@RequestParam(required = false) String categoria) {
        return servicio.listar(categoria);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un producto (público)")
    public ProductoRespuesta obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un producto (ADMIN)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public ProductoRespuesta crear(@Valid @RequestBody ProductoSolicitud datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un producto (ADMIN)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public ProductoRespuesta actualizar(@PathVariable String id, @Valid @RequestBody ProductoSolicitud datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un producto (ADMIN)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public void eliminar(@PathVariable String id) {
        servicio.eliminar(id);
        inventario.eliminarStock(id);
    }
}
