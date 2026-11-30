package cl.lunaypapel.inventario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.lunaypapel.comun.errores.ConflictoException;
import cl.lunaypapel.inventario.servicio.InventarioServicio;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class InventarioIT {

    @Autowired
    MockMvc http;

    @Autowired
    InventarioServicio servicio;

    private int cantidad(String producto) {
        return servicio.obtener(producto).cantidad();
    }

    @Test
    void reservarEsIdempotenteYLiberarDevuelveElStock() {
        servicio.crear("goma", 10, 2, "prueba");
        String referencia = UUID.randomUUID().toString();

        servicio.reservar(referencia, "goma", 4);
        servicio.reservar(referencia, "goma", 4);
        assertEquals(6, cantidad("goma"));

        servicio.reservar(referencia, "goma", 1);
        assertEquals(9, cantidad("goma"));

        servicio.liberar(referencia);
        servicio.liberar(referencia);
        assertEquals(10, cantidad("goma"));
    }

    @Test
    void noSePuedeVenderMasDeLoQueHay() {
        servicio.crear("regla", 2, 0, "prueba");

        assertThrows(ConflictoException.class,
                () -> servicio.reservar(UUID.randomUUID().toString(), "regla", 3));
        assertEquals(2, cantidad("regla"));
    }

    @Test
    void lasRutasInternasExigenLaClave() throws Exception {
        servicio.crear("tijera", 5, 1, "prueba");
        String ruta = "/api/interno/reservas/" + UUID.randomUUID();
        String cuerpo = "{\"productoId\":\"tijera\",\"cantidad\":1}";

        http.perform(put(ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());
        http.perform(put(ruta).header("X-Clave-Interna", "otra")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());
        http.perform(put(ruta).header("X-Clave-Interna", "clave-de-prueba")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isNoContent());
    }

    @Test
    void elInventarioEsSoloParaElPersonal() throws Exception {
        http.perform(get("/api/inventario")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isForbidden());
        http.perform(get("/api/inventario")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VENDEDOR"))))
                .andExpect(status().isOk());
        http.perform(delete("/api/inventario/goma")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VENDEDOR"))))
                .andExpect(status().isForbidden());
    }
}
