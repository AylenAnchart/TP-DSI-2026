package ar.utn.donatrack.donaciones;

import ar.utn.donatrack.donaciones.compartido.application.Notificador;
import ar.utn.donatrack.donaciones.compartido.application.PublicadorEventos;
import ar.utn.donatrack.donaciones.compartido.application.ServicioCuentas;
import ar.utn.donatrack.donaciones.compartido.application.ServicioLogistica;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas exploratorias: Swagger es público. Lo mantenemos en el entorno de la entrega (documenta la API y cada
 * endpoint sigue exigiendo su token), pero en un ambiente real se apaga con
 * {@code SPRINGDOC_API_DOCS_ENABLED=false} y {@code SPRINGDOC_SWAGGER_UI_ENABLED=false}. Este test garantiza que
 * apagarlo realmente lo apaga y que la seguridad no deja nada colgado.
 */
@SpringBootTest(properties = {"springdoc.api-docs.enabled=false", "springdoc.swagger-ui.enabled=false"})
@AutoConfigureMockMvc
@AutoConfigureObservability(tracing = false)
@ActiveProfiles("test")
class DocumentacionApiApagadaTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ServicioCuentas cuentas;
    @MockitoBean
    ServicioLogistica logistica;
    @MockitoBean
    Notificador notificador;
    @MockitoBean
    PublicadorEventos eventos;

    @Test
    void conLaDocumentacionApagadaNoSeExponeNiElEsquemaNiLaInterfaz() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isNotFound());
        mvc.perform(get("/swagger-ui.html")).andExpect(status().isNotFound());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isNotFound());
    }
}
