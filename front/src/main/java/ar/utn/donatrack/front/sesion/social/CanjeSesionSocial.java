package ar.utn.donatrack.front.sesion.social;

import ar.utn.donatrack.front.api.Apis;
import ar.utn.donatrack.front.api.ErrorApi;
import ar.utn.donatrack.front.api.ServicioNoDisponible;
import ar.utn.donatrack.front.sesion.UsuarioSesion;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

import java.util.Map;

/**
 * Canjea la identidad que verificó Google (email con email_verified=true) por la sesión de la cuenta de DonaTrack.
 * El front se identifica ante Autenticación con su token de servicio: el navegador nunca puede pedir este canje.
 */
public class CanjeSesionSocial {

    static final String CLIENTE = "front";

    private final Apis apis;
    private final String secreto;

    public CanjeSesionSocial(Apis apis, String secreto) {
        this.apis = apis;
        this.secreto = secreto;
    }

    public UsuarioSesion canjear(String email, Boolean emailVerificado) {
        if (email == null || email.isBlank() || !Boolean.TRUE.equals(emailVerificado)) {
            throw fallo("email_no_verificado", "Google no informó un email verificado para esa cuenta");
        }
        try {
            Map<String, Object> token = apis.autenticacion().post("/api/auth/token-servicio",
                    Map.of("clientId", CLIENTE, "clientSecret", secreto));
            Map<String, Object> sesion = apis.autenticacion().postConToken("/api/auth/social", Map.of("email", email),
                    String.valueOf(token.get("accessToken")));
            return UsuarioSesion.desde(sesion);
        } catch (ErrorApi e) {
            throw fallo("cuenta_no_habilitada", e.getMessage());
        } catch (ServicioNoDisponible e) {
            throw fallo("servicio_no_disponible", "No pudimos validar tu cuenta en este momento. Probá de nuevo en un rato.");
        }
    }

    private static OAuth2AuthenticationException fallo(String codigo, String mensaje) {
        return new OAuth2AuthenticationException(new OAuth2Error(codigo), mensaje);
    }
}
