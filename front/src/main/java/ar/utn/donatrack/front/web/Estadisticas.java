package ar.utn.donatrack.front.web;

import ar.utn.donatrack.front.api.Apis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Estadísticas de los paneles. Son un complemento: si el servicio falla, el panel se muestra igual sin los gráficos
 * (degradación elegante) en lugar de convertirse en una página de error.
 */
public final class Estadisticas {

    private static final Logger log = LoggerFactory.getLogger(Estadisticas.class);

    private Estadisticas() {
    }

    public static Map<String, Object> de(Apis apis) {
        try {
            return apis.donaciones().get("/api/donaciones/estadisticas");
        } catch (RuntimeException e) {
            log.warn("Panel sin gráficos: no se pudieron obtener las estadísticas ({})", e.getMessage());
            return null;
        }
    }
}
