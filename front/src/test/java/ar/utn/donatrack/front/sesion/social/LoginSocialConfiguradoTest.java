package ar.utn.donatrack.front.sesion.social;

import ar.utn.donatrack.front.api.Apis;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Con las credenciales de Google configuradas, el login ofrece "Ingresar con Google" y el flujo OIDC arranca. */
@SpringBootTest(properties = {"GOOGLE_CLIENT_ID=cliente-de-prueba", "GOOGLE_CLIENT_SECRET=secreto-de-prueba"})
@AutoConfigureMockMvc
class LoginSocialConfiguradoTest {

    @Autowired
    MockMvc mvc;
    @MockitoBean
    Apis apis;

    @Test
    void elLoginOfreceGoogle() throws Exception {
        String html = mvc.perform(get("/login")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(html).contains("Ingresar con Google", "/oauth2/authorization/google");
    }

    @Test
    void elBotonLlevaAGoogleConOpenIdYEmail() throws Exception {
        String destino = mvc.perform(get("/oauth2/authorization/google")).andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();

        assertThat(destino).startsWith("https://accounts.google.com/")
                .contains("client_id=cliente-de-prueba", "scope=openid%20email%20profile", "state=", "nonce=");
    }
}
