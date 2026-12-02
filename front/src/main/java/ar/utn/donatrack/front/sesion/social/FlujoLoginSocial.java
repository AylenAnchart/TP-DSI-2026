package ar.utn.donatrack.front.sesion.social;

import ar.utn.donatrack.front.sesion.UsuarioSesion;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import java.io.Serial;
import java.util.List;

/**
 * Piezas del flujo "Ingresar con Google": Spring valida el id_token (firma, emisor, audiencia, nonce); acá se canjea
 * el email verificado por la sesión de DonaTrack y se reemplaza la autenticación de Google por la nuestra, para que
 * el resto del front vea siempre un {@link UsuarioSesion} (mismo principal que el login con clave).
 */
public final class FlujoLoginSocial {

    /** Atributo de sesión con el motivo del último rechazo, para mostrarlo en /login?social. */
    public static final String ERROR = "DONATRACK_ERROR_SOCIAL";

    private FlujoLoginSocial() {
    }

    public static OAuth2UserService<OidcUserRequest, OidcUser> usuarios(CanjeSesionSocial canje) {
        OidcUserService google = new OidcUserService();
        return pedido -> {
            OidcUser u = google.loadUser(pedido);
            return new UsuarioGoogle(u, canje.canjear(u.getEmail(), u.getEmailVerified()));
        };
    }

    /** Cambia el token de Google por el de DonaTrack, lo guarda en la sesión y sigue con el aterrizaje por rol. */
    public static AuthenticationSuccessHandler exito(AuthenticationSuccessHandler aterrizaje) {
        HttpSessionSecurityContextRepository repositorio = new HttpSessionSecurityContextRepository();
        return (request, response, authentication) -> {
            UsuarioSesion u = ((UsuarioGoogle) authentication.getPrincipal()).sesion();
            Authentication nuestra = new UsernamePasswordAuthenticationToken(u, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + u.rol())));
            SecurityContext contexto = SecurityContextHolder.createEmptyContext();
            contexto.setAuthentication(nuestra);
            SecurityContextHolder.setContext(contexto);
            repositorio.saveContext(contexto, request, response);
            aterrizaje.onAuthenticationSuccess(request, response, nuestra);
        };
    }

    public static AuthenticationFailureHandler fallo() {
        return (request, response, e) -> {
            sesion(request).setAttribute(ERROR, e.getMessage());
            response.sendRedirect(request.getContextPath() + "/login?social");
        };
    }

    private static jakarta.servlet.http.HttpSession sesion(HttpServletRequest request) {
        return request.getSession(true);
    }

    /** Principal transitorio: vive sólo entre la validación de Google y el handler de éxito. */
    static final class UsuarioGoogle extends DefaultOidcUser {

        @Serial
        private static final long serialVersionUID = 1L;
        private final UsuarioSesion sesion;

        UsuarioGoogle(OidcUser google, UsuarioSesion sesion) {
            super(google.getAuthorities(), google.getIdToken(), google.getUserInfo());
            this.sesion = sesion;
        }

        UsuarioSesion sesion() {
            return sesion;
        }
    }
}
