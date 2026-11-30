package cl.lunaypapel.pedidos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.lunaypapel.comun.errores.ConflictoException;
import cl.lunaypapel.pedidos.cliente.ClienteInventario;
import cl.lunaypapel.pedidos.cliente.ClienteProductos;
import cl.lunaypapel.pedidos.repositorio.PedidoRepositorio;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** productos-service e inventario-service se reemplazan por dobles: aquí se prueba la lógica de pedidos. */
@SpringBootTest
@AutoConfigureMockMvc
class PedidosIT {

    private static final String ORDEN = """
            {"nombre":"Sofía Rojas","correo":"sofia@correo.cl","productoId":"cuaderno-punteado","cantidad":2,"total":1}""";

    @Autowired
    MockMvc http;

    @Autowired
    ObjectMapper json;

    @Autowired
    PedidoRepositorio pedidos;

    @MockitoBean
    ClienteProductos productos;

    @MockitoBean
    ClienteInventario inventario;

    @BeforeEach
    void preparar() {
        pedidos.deleteAll();
        when(productos.buscar("cuaderno-punteado")).thenReturn(Optional.of(
                new ClienteProductos.ProductoCatalogo("cuaderno-punteado", "Cuaderno Punteado", 6990)));
    }

    private RequestPostProcessor usuario(long id, String rol) {
        return jwt().jwt(j -> j.subject("u" + id + "@prueba.cl").claim("uid", id).claim("rol", rol))
                .authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    private long crear() throws Exception {
        String respuesta = http.perform(post("/api/pedidos").with(usuario(1, "CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON).content(ORDEN))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(13980))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("id").asLong();
    }

    @Test
    void elTotalSaleDelCatalogoYSeReservaStock() throws Exception {
        crear();
        verify(inventario).reservar(anyString(), eq("cuaderno-punteado"), eq(2));
    }

    @Test
    void sinStockNoSeGuardaElPedido() throws Exception {
        doThrow(new ConflictoException("Stock insuficiente"))
                .when(inventario).reservar(anyString(), anyString(), anyInt());

        http.perform(post("/api/pedidos").with(usuario(1, "CLIENTE"))
                .contentType(MediaType.APPLICATION_JSON).content(ORDEN))
                .andExpect(status().isConflict());
        assertEquals(0, pedidos.count());
    }

    @Test
    void cadaClienteVeSoloSusPedidos() throws Exception {
        long id = crear();

        http.perform(get("/api/pedidos/" + id).with(usuario(2, "CLIENTE"))).andExpect(status().isForbidden());
        http.perform(get("/api/pedidos/" + id).with(usuario(9, "VENDEDOR"))).andExpect(status().isOk());
        http.perform(get("/api/pedidos").with(usuario(1, "CLIENTE"))).andExpect(status().isForbidden());
    }

    @Test
    void losEstadosSiguenElOrdenYCancelarDevuelveElStock() throws Exception {
        long id = crear();

        http.perform(patch("/api/pedidos/" + id + "/estado").with(usuario(9, "VENDEDOR"))
                .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"ENTREGADO\"}"))
                .andExpect(status().isConflict());
        http.perform(patch("/api/pedidos/" + id + "/cancelar").with(usuario(1, "CLIENTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));
        verify(inventario).liberar(anyString());
    }
}
