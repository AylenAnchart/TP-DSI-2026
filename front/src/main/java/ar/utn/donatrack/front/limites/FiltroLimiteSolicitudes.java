package ar.utn.donatrack.front.limites;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Aplica {@link PoliticaLimite} a cada solicitud. Se registra ANTES de Spring Security
 * (ver {@link ConfiguracionLimites}): un intento de fuerza bruta se corta antes de procesar la clave.
 * Clave del cliente: la IP de la conexión. Detrás de un proxy habría que usar X-Forwarded-For
 * SÓLO si el proxy es de confianza (si no, el atacante falsifica la IP y evade el límite).
 */
public class FiltroLimiteSolicitudes extends OncePerRequestFilter {

    private final LimitadorSolicitudes limitador;
    private final MeterRegistry metricas;

    public FiltroLimiteSolicitudes(LimitadorSolicitudes limitador, MeterRegistry metricas) {
        this.limitador = limitador;
        this.metricas = metricas;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain cadena)
            throws ServletException, IOException {
        Optional<PoliticaLimite> politica = PoliticaLimite.para(req.getMethod(), req.getRequestURI());
        if (politica.isEmpty()) {
            cadena.doFilter(req, res);
            return;
        }
        LimitadorSolicitudes.Resultado r = limitador.consumir(politica.get(), req.getRemoteAddr());
        res.setHeader("X-RateLimit-Remaining", String.valueOf(r.restantes()));
        if (r.permitida()) {
            cadena.doFilter(req, res);
            return;
        }
        metricas.counter("donatrack.limite.rechazos", "politica", politica.get().name()).increment();
        res.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        res.setHeader("Retry-After", String.valueOf(r.esperarSegundos()));
        String detalle = "Demasiadas solicitudes. Probá de nuevo en " + r.esperarSegundos() + " segundos.";
        String accept = Optional.ofNullable(req.getHeader("Accept")).orElse("");
        if (accept.contains("text/html")) {
            // Una persona en el navegador: página con el estilo del sitio y forma de volver (no texto plano).
            res.setContentType("text/html;charset=UTF-8");
            res.getOutputStream().write(PAGINA.formatted(r.esperarSegundos()).getBytes(StandardCharsets.UTF_8));
        } else {
            // Una llamada desde JavaScript (GPS, polling): Problem Details como el resto de las APIs.
            res.setContentType("application/problem+json");
            res.getOutputStream().write(("{\"type\":\"about:blank\",\"title\":\"Demasiadas solicitudes\",\"status\":429,\"detail\":\""
                    + detalle + "\"}").getBytes(StandardCharsets.UTF_8));
        }
    }

    /** Sin datos del pedido (sólo los segundos, un entero): no hay nada que escapar. */
    private static final String PAGINA = """
            <!doctype html>
            <html lang="es">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>Demasiadas solicitudes · DonaTrack</title>
              <link rel="stylesheet" href="/css/donatrack.css">
            </head>
            <body>
              <main class="contenedor" style="max-width:640px">
                <div class="tarjeta mt-4">
                  <h1>Hiciste muchas solicitudes seguidas</h1>
                  <p>Por seguridad, esperá <strong>%d segundos</strong> antes de volver a intentar.</p>
                  <p class="fila mt-4"><a class="boton" href="/">Volver al inicio</a>
                     <a class="boton secundario" href="/login">Ir a ingresar</a></p>
                </div>
              </main>
            </body>
            </html>
            """;
}
