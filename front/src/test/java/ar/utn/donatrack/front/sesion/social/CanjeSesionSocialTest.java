package ar.utn.donatrack.front.sesion.social;

import ar.utn.donatrack.front.api.Apis;
import ar.utn.donatrack.front.api.ClienteApi;
import ar.utn.donatrack.front.api.ErrorApi;
import ar.utn.donatrack.front.sesion.UsuarioSesion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Bonus "SSO con social login": Google ya verificó la identidad; el front se identifica como servicio y canjea el
 * email verificado por la sesión de la cuenta de DonaTrack.
 */
class CanjeSesionSocialTest {

    private final Apis apis = mock(Apis.class);
    private final ClienteApi autenticacion = mock(ClienteApi.class);
    private final CanjeSesionSocial canje = new CanjeSesionSocial(apis, "secreto-front");

    @BeforeEach
    void preparar() {
        when(apis.autenticacion()).thenReturn(autenticacion);
        when(autenticacion.post("/api/auth/token-servicio", Map.of("clientId", "front", "clientSecret", "secreto-front")))
                .thenReturn(Map.of("accessToken", "token-del-front", "expiraEnSegundos", 900));
    }

    @Test
    void conEmailVerificadoDevuelveLaSesionDeLaCuenta() {
        when(autenticacion.postConToken("/api/auth/social", Map.of("email", "ana@gmail.com"), "token-del-front"))
                .thenReturn(Map.of("usuarioId", "u1", "email", "ana@gmail.com", "nombre", "Ana Pérez", "rol", "DONANTE",
                        "perfil", "HUMANA", "referencia", "d1", "token", Map.of("accessToken", "jwt-ana")));

        UsuarioSesion u = canje.canjear("ana@gmail.com", true);

        assertThat(u.rol()).isEqualTo("DONANTE");
        assertThat(u.referencia()).isEqualTo("d1");
        assertThat(u.token()).isEqualTo("jwt-ana");
    }

    @Test
    void sinEmailVerificadoNoSeIntentaNada() {
        assertThatThrownBy(() -> canje.canjear("ana@gmail.com", false))
                .isInstanceOf(OAuth2AuthenticationException.class).hasMessageContaining("verificado");
        assertThatThrownBy(() -> canje.canjear(null, null)).isInstanceOf(OAuth2AuthenticationException.class);
        verify(autenticacion, never()).postConToken(anyString(), any(), anyString());
    }

    @Test
    void siNoHayCuentaSeMuestraElMotivo() {
        when(autenticacion.postConToken(anyString(), any(), anyString()))
                .thenThrow(new ErrorApi(422, "No hay una cuenta de DonaTrack con ese email: registrate primero", Map.of()));

        assertThatThrownBy(() -> canje.canjear("nadie@gmail.com", true))
                .isInstanceOf(OAuth2AuthenticationException.class).hasMessageContaining("registrate");
    }
}
