package cl.lunaypapel.productos.web;

import cl.lunaypapel.comun.documentacion.ConfiguracionOpenApi;
import cl.lunaypapel.productos.dto.CategoriaRespuesta;
import cl.lunaypapel.productos.dto.CategoriaSolicitud;
import cl.lunaypapel.productos.servicio.CategoriaServicio;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "CRUD de categorías")
public class CategoriaControlador {

    private final CategoriaServicio servicio;

    public CategoriaControlador(CategoriaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @Operation(summary = "Listar categorías (público)")
    public List<CategoriaRespuesta> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver una categoría (público)")
    public CategoriaRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una categoría (ADMIN)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public CategoriaRespuesta crear(@Valid @RequestBody CategoriaSolicitud datos) {
        return servicio.crear(datos.nombre());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Renombrar una categoría (ADMIN)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public CategoriaRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaSolicitud datos) {
        return servicio.actualizar(id, datos.nombre());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una categoría sin productos (ADMIN)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
