package ar.utn.donatrack.front.limites;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * El filtro está registrado en la app real y corre ANTES de Spring Security: sin token CSRF las
 * primeras solicitudes dan 403, pero al agotar el cupo la respuesta es 429 sin llegar a la seguridad.
 */
@SpringBootTest
@AutoConfigureMockMvc
class LimiteSolicitudesIntegracionTest {

    @Autowired
    MockMvc mvc;

    @Test
    void elLoginRepetidoDesdeLaMismaIpTermina429() throws Exception {
        for (int i = 0; i < PoliticaLimite.AUTENTICACION.capacidad(); i++) {
            mvc.perform(post("/login").with(r -> { r.setRemoteAddr("203.0.113.7"); return r; })
                    .param("email", "x@x.com").param("clave", "mala"));
        }
        mvc.perform(post("/login").with(r -> { r.setRemoteAddr("203.0.113.7"); return r; })
                        .param("email", "x@x.com").param("clave", "mala"))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"));
    }

    private void agotarLogin(String ip) throws Exception {
        for (int i = 0; i < PoliticaLimite.AUTENTICACION.capacidad(); i++) {
            mvc.perform(post("/login").with(r -> { r.setRemoteAddr(ip); return r; }).param("email", "x@x.com").param("clave", "mala"));
        }
    }

    /** Informe de pruebas (problema 12): la persona bloqueada veía texto plano sin estilos ni forma de volver. */
    @Test
    void unaPersonaEnElNavegadorVeUnaPaginaDelSitioConEnlaceParaVolver() throws Exception {
        agotarLogin("203.0.113.8");
        mvc.perform(post("/login").with(r -> { r.setRemoteAddr("203.0.113.8"); return r; })
                        .header("Accept", "text/html,application/xhtml+xml").param("email", "x@x.com").param("clave", "mala"))
                .andExpect(status().isTooManyRequests())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("/css/donatrack.css")))
                .andExpect(content().string(containsString("href=\"/\"")))
                .andExpect(content().string(containsString("segundos")));
    }

    @Test
    void unaLlamadaDesdeJavascriptRecibeProblemDetails() throws Exception {
        agotarLogin("203.0.113.9");
        mvc.perform(post("/login").with(r -> { r.setRemoteAddr("203.0.113.9"); return r; })
                        .header("Accept", "application/json").param("email", "x@x.com").param("clave", "mala"))
                .andExpect(status().isTooManyRequests())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(429))
                .andExpect(jsonPath("$.detail", containsString("segundos")));
    }
}
