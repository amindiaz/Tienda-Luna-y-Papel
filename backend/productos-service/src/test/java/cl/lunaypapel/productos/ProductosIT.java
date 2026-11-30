package cl.lunaypapel.productos;

import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.lunaypapel.productos.cliente.ClienteInventario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
class ProductosIT {

    private static final String LAPIZ = """
            {"nombre":"Lápiz Mina","categoria":"escritura","descripcion":"Lápiz de madera","precio":500}""";

    @Autowired
    MockMvc http;

    @MockitoBean
    ClienteInventario inventario;

    private RequestPostProcessor rol(String rol) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Test
    void elCatalogoOriginalEsPublico() throws Exception {
        http.perform(get("/api/productos/cuaderno-punteado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(6990));
    }

    /** Los mismos ids que usa inventario-service para el stock de partida. */
    @Test
    void elCatalogoOriginalConservaSusIds() throws Exception {
        for (String id : new String[] {"cuaderno-punteado", "set-destacadores", "planificador-semanal", "estuche-tela"}) {
            http.perform(get("/api/productos/" + id)).andExpect(status().isOk());
        }
    }

    @Test
    void soloElAdministradorModificaElCatalogo() throws Exception {
        http.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(LAPIZ))
                .andExpect(status().isUnauthorized());
        http.perform(post("/api/productos").with(rol("VENDEDOR"))
                .contentType(MediaType.APPLICATION_JSON).content(LAPIZ))
                .andExpect(status().isForbidden());
    }

    @Test
    void cicloCompletoDeUnProducto() throws Exception {
        http.perform(post("/api/productos").with(rol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(LAPIZ))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("lapiz-mina"))
                .andExpect(jsonPath("$.categoria").value("ESCRITURA"));
        http.perform(post("/api/productos").with(rol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(LAPIZ))
                .andExpect(status().isConflict());
        http.perform(put("/api/productos/lapiz-mina").with(rol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(LAPIZ.replace("500", "600")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(600));
        http.perform(delete("/api/productos/lapiz-mina").with(rol("ADMIN")))
                .andExpect(status().isNoContent());
        http.perform(get("/api/productos/lapiz-mina")).andExpect(status().isNotFound());
        verify(inventario).eliminarStock("lapiz-mina");
    }

    @Test
    void rechazaDatosNoValidosIndicandoElCampo() throws Exception {
        http.perform(post("/api/productos").with(rol("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content(LAPIZ.replace("500", "-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.precio").exists());
    }
}
