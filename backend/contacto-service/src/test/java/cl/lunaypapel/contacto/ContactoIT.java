package cl.lunaypapel.contacto;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
class ContactoIT {

    @Autowired
    MockMvc http;

    @Autowired
    ObjectMapper json;

    private RequestPostProcessor rol(String rol) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + rol));
    }

    @Test
    void cualquieraEnviaPeroSoloElPersonalGestiona() throws Exception {
        String respuesta = http.perform(post("/api/mensajes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nombre":"Sofía","correo":"sofia@correo.cl","asunto":"Consulta",
                         "texto":"¿Tienen cuadernos rayados?"}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(respuesta).get("id").asLong();

        http.perform(get("/api/mensajes")).andExpect(status().isUnauthorized());
        http.perform(get("/api/mensajes").with(rol("CLIENTE"))).andExpect(status().isForbidden());
        http.perform(put("/api/mensajes/" + id).with(rol("VENDEDOR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"LEIDO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("LEIDO"));
        http.perform(delete("/api/mensajes/" + id).with(rol("VENDEDOR"))).andExpect(status().isForbidden());
        http.perform(delete("/api/mensajes/" + id).with(rol("ADMIN"))).andExpect(status().isNoContent());
        http.perform(get("/api/mensajes/" + id).with(rol("ADMIN"))).andExpect(status().isNotFound());
    }
}
