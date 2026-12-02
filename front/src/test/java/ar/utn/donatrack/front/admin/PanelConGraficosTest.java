package ar.utn.donatrack.front.admin;

import ar.utn.donatrack.front.api.Apis;
import ar.utn.donatrack.front.api.ClienteApi;
import ar.utn.donatrack.front.api.ServicioNoDisponible;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Entrega final: el panel de administración muestra gráficos, y si las estadísticas fallan el panel sigue andando. */
@SpringBootTest
@AutoConfigureMockMvc
class PanelConGraficosTest {

    @Autowired
    MockMvc mvc;
    @MockitoBean
    Apis apis;

    private final ClienteApi donaciones = mock(ClienteApi.class);

    private static Map<String, Object> conteo(String clave, String etiqueta, long cantidad) {
        return Map.of("clave", clave, "etiqueta", etiqueta, "cantidad", cantidad);
    }

    @BeforeEach
    void preparar() {
        when(apis.donaciones()).thenReturn(donaciones);
        when(apis.logistica()).thenReturn(mock(ClienteApi.class));
        when(apis.notificaciones()).thenReturn(mock(ClienteApi.class));
        when(donaciones.lista(anyString())).thenReturn(List.of());
    }

    private static UsernamePasswordAuthenticationToken admin() {
        UsuarioSesion u = new UsuarioSesion("u1", "admin@donatrack.org", "Admin", "ADMIN", null, "ref", "token");
        return new UsernamePasswordAuthenticationToken(u, null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    private String panel() throws Exception {
        return mvc.perform(get("/admin").with(authentication(admin())))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    void muestraLosGraficosPorMesEstadoYCategoria() throws Exception {
        when(donaciones.get("/api/donaciones/estadisticas")).thenReturn(Map.of("total", 54, "bienes", 1800,
                "porMes", List.of(conteo("2026-11", "2026-11", 9), conteo("2026-12", "2026-12", 3)),
                "porEstado", List.of(conteo("ENTREGADA", "Entregada", 39)),
                "porCategoria", List.of(conteo("Alimentos", "Alimentos", 20))));

        String html = panel();

        assertThat(html).contains("Donaciones por mes", "Por estado", "Por categoría", "nov", "Entregada", "Alimentos",
                "1800");
        // Accesible: cada gráfico tiene su descripción textual para lectores de pantalla.
        assertThat(html).contains("role=\"img\"", "aria-label=\"nov: 9 donaciones\"");
    }

    @Test
    void siLasEstadisticasNoEstanDisponiblesElPanelIgualCarga() throws Exception {
        when(donaciones.get("/api/donaciones/estadisticas")).thenThrow(new ServicioNoDisponible("donaciones", new RuntimeException("caído")));

        assertThat(panel()).contains("Panel de administración").doesNotContain("Donaciones por mes");
    }
}
