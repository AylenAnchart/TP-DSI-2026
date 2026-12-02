package ar.utn.donatrack.front.sesion.social;

import ar.utn.donatrack.front.api.Apis;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;

/**
 * Login social con Google (bonus). Se activa SÓLO si existen GOOGLE_CLIENT_ID y GOOGLE_CLIENT_SECRET (credenciales
 * que el equipo crea en Google Cloud Console, con redirect URI {baseUrl}/login/oauth2/code/google). Sin ellas no
 * hay registro de clientes, ni botón, ni endpoints OAuth2: el login con email y clave funciona igual.
 */
@Configuration
@ConditionalOnProperty(name = {"GOOGLE_CLIENT_ID", "GOOGLE_CLIENT_SECRET"})
class ConfiguracionLoginSocial {

    @Bean
    ClientRegistrationRepository registrosOAuth2(@Value("${GOOGLE_CLIENT_ID}") String id,
                                                 @Value("${GOOGLE_CLIENT_SECRET}") String secreto) {
        return new InMemoryClientRegistrationRepository(CommonOAuth2Provider.GOOGLE.getBuilder("google")
                .clientId(id)
                .clientSecret(secreto)
                .scope("openid", "email", "profile")
                .build());
    }

    @Bean
    CanjeSesionSocial canjeSesionSocial(Apis apis, @Value("${donatrack.front.secreto-servicio}") String secreto) {
        return new CanjeSesionSocial(apis, secreto);
    }
}
