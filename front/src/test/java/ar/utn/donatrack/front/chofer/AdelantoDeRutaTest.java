package ar.utn.donatrack.front.chofer;

import ar.utn.donatrack.front.api.Apis;
import ar.utn.donatrack.front.api.ClienteApi;
import ar.utn.donatrack.front.sesion.UsuarioSesion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Informe de pruebas (problema 9), decisión del equipo: adelantar una ruta se permite con confirmación.
 * El chofer ve que la ruta es de otro día antes de confirmar, y el front pide el inicio con adelantar=true.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AdelantoDeRutaTest {

    @Autowired
    MockMvc mvc;
    @MockitoBean
    Apis apis;

    private final ClienteApi logistica = mock(ClienteApi.class);
    private final UUID id = UUID.randomUUID();

    @BeforeEach
    void preparar() {
        when(apis.logistica()).thenReturn(logistica);
        when(apis.notificaciones()).thenReturn(mock(ClienteApi.class));
        when(logistica.lista(anyString(), any())).thenReturn(List.of());
    }

    private static UsernamePasswordAuthenticationToken chofer() {
        UsuarioSesion u = new UsuarioSesion("c1", "chofer@x.org", "Chofer", "CHOFER", null, "AE123BC", "token");
        return new UsernamePasswordAuthenticationToken(u, null, List.of(new SimpleGrantedAuthority("ROLE_CHOFER")));
    }

    private void rutaDel(String fecha) {
        when(logistica.get(anyString(), eq(id))).thenReturn(Map.of("id", id.toString(), "fecha", fecha,
                "estado", "PLANIFICADA", "patente", "AE123BC", "paradas", List.of()));
    }

    @Test
    void unaRutaDeOtroDiaAvisaLaFechaYPideConfirmarElAdelanto() throws Exception {
        rutaDel("2099-01-01");
        mvc.perform(get("/chofer/rutas/{id}", id).with(authentication(chofer())).with(r -> { r.setRemoteAddr("198.51.100.90"); return r; }))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("planificada para el 01/01/2099")))
                .andExpect(content().string(containsString("name=\"adelantar\" value=\"true\"")));
    }

    @Test
    void laRutaDeHoyOAtrasadaSeIniciaSinAdelanto() throws Exception {
        rutaDel("2020-01-01");
        mvc.perform(get("/chofer/rutas/{id}", id).with(authentication(chofer())).with(r -> { r.setRemoteAddr("198.51.100.91"); return r; }))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("name=\"adelantar\""))));
    }

    @Test
    void elInicioConfirmadoLlegaALogisticaConAdelantar() throws Exception {
        mvc.perform(post("/chofer/rutas/{id}/inicio", id).param("adelantar", "true").with(csrf())
                        .with(authentication(chofer())).with(r -> { r.setRemoteAddr("198.51.100.92"); return r; }))
                .andExpect(status().is3xxRedirection());
        verify(logistica).post(eq("/api/rutas/{id}/inicio?adelantar={a}"), isNull(), eq(id), eq(true));
    }
}
