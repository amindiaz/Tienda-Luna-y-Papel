package cl.lunaypapel.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Recorre registro, login, roles y renovación con tokens reales firmados por el servicio. */
@SpringBootTest
@AutoConfigureMockMvc
class AutenticacionIT {

    @Autowired
    MockMvc http;

    @Autowired
    ObjectMapper json;

    private ResultActions enviar(String ruta, Map<String, String> cuerpo) throws Exception {
        return http.perform(post(ruta).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(cuerpo)));
    }

    private JsonNode leer(ResultActions resultado) throws Exception {
        return json.readTree(resultado.andReturn().getResponse().getContentAsString());
    }

    private JsonNode registrar(String correo) throws Exception {
        return leer(enviar("/api/auth/registro",
                Map.of("nombre", "Persona Prueba", "correo", correo, "clave", "Prueba.2026"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.rol").value("CLIENTE")));
    }

    @Test
    void elTokenDeAccesoPermiteVerElPerfilPeroNoAdministrarUsuarios() throws Exception {
        String token = registrar("perfil@prueba.cl").get("tokenAcceso").asText();

        http.perform(get("/api/auth/yo").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("perfil@prueba.cl"));
        http.perform(get("/api/usuarios").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        http.perform(get("/api/auth/yo")).andExpect(status().isUnauthorized());
    }

    @Test
    void elAdministradorPuedeListarUsuarios() throws Exception {
        String token = leer(enviar("/api/auth/login",
                Map.of("correo", "ADMIN@prueba.cl", "clave", "Admin.Prueba1"))
                .andExpect(status().isOk())).get("tokenAcceso").asText();

        http.perform(get("/api/usuarios").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void unTokenDeRenovacionSirveUnaSolaVezYSuReusoCierraLasSesiones() throws Exception {
        String primero = registrar("rotacion@prueba.cl").get("tokenRefresco").asText();
        String segundo = leer(enviar("/api/auth/refrescar", Map.of("tokenRefresco", primero))
                .andExpect(status().isOk())).get("tokenRefresco").asText();

        Thread.sleep(5);
        enviar("/api/auth/refrescar", Map.of("tokenRefresco", primero)).andExpect(status().isUnauthorized());
        enviar("/api/auth/refrescar", Map.of("tokenRefresco", segundo)).andExpect(status().isUnauthorized());
    }

    @Test
    void cerrarSesionRevocaElTokenDeRenovacion() throws Exception {
        String token = registrar("salida@prueba.cl").get("tokenRefresco").asText();

        enviar("/api/auth/logout", Map.of("tokenRefresco", token)).andExpect(status().isNoContent());
        enviar("/api/auth/refrescar", Map.of("tokenRefresco", token)).andExpect(status().isUnauthorized());
    }

    @Test
    void tresIntentosFallidosBloqueanLaCuenta() throws Exception {
        registrar("bloqueo@prueba.cl");
        for (int i = 0; i < 3; i++) {
            enviar("/api/auth/login", Map.of("correo", "bloqueo@prueba.cl", "clave", "Mala.clave1"))
                    .andExpect(status().isUnauthorized());
        }
        enviar("/api/auth/login", Map.of("correo", "bloqueo@prueba.cl", "clave", "Prueba.2026"))
                .andExpect(status().isUnauthorized());
    }
}
