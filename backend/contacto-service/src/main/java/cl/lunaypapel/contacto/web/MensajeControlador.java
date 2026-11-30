package cl.lunaypapel.contacto.web;

import cl.lunaypapel.comun.documentacion.ConfiguracionOpenApi;
import cl.lunaypapel.contacto.dto.AcuseRespuesta;
import cl.lunaypapel.contacto.dto.MensajeRespuesta;
import cl.lunaypapel.contacto.dto.MensajeSolicitud;
import cl.lunaypapel.contacto.dto.SeguimientoSolicitud;
import cl.lunaypapel.contacto.modelo.EstadoMensaje;
import cl.lunaypapel.contacto.servicio.MensajeServicio;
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
@RequestMapping("/api/mensajes")
@Tag(name = "Mensajes", description = "CRUD de mensajes de contacto")
public class MensajeControlador {

    private final MensajeServicio servicio;

    public MensajeControlador(MensajeServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar un mensaje (público)")
    public AcuseRespuesta crear(@Valid @RequestBody MensajeSolicitud datos) {
        return new AcuseRespuesta(servicio.crear(datos), "Recibimos tu mensaje");
    }

    @GetMapping
    @Operation(summary = "Listar mensajes (ADMIN, VENDEDOR)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public List<MensajeRespuesta> listar(@RequestParam(required = false) EstadoMensaje estado) {
        return servicio.listar(estado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un mensaje (ADMIN, VENDEDOR)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public MensajeRespuesta obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cambiar estado y nota interna (ADMIN, VENDEDOR)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public MensajeRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody SeguimientoSolicitud datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un mensaje (ADMIN)")
    @SecurityRequirement(name = ConfiguracionOpenApi.ESQUEMA)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
