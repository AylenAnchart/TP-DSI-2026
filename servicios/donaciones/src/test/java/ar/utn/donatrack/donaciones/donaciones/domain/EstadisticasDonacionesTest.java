package ar.utn.donatrack.donaciones.donaciones.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import static ar.utn.donatrack.donaciones.donaciones.domain.EstadoDonacion.EN_DEPOSITO;
import static ar.utn.donatrack.donaciones.donaciones.domain.EstadoDonacion.ENTREGADA;
import static ar.utn.donatrack.donaciones.donaciones.domain.EstadoDonacion.VENCIDA;
import static org.assertj.core.api.Assertions.assertThat;

/** Entrega final: los gráficos de los paneles (por estado, por mes y por categoría). */
class EstadisticasDonacionesTest {

    private final ZoneId zona = ZoneId.of("America/Argentina/Buenos_Aires");

    private static ResumenDonacion r(EstadoDonacion estado, String categoria, String registrada, int cantidad) {
        return new ResumenDonacion(estado, categoria, Instant.parse(registrada), cantidad);
    }

    private final List<ResumenDonacion> resumenes = List.of(
            r(ENTREGADA, "Alimentos", "2026-11-10T15:00:00Z", 100),
            r(EN_DEPOSITO, "Alimentos", "2026-12-01T15:00:00Z", 50),
            r(ENTREGADA, "Mobiliario", "2026-09-12T15:00:00Z", 4),
            r(VENCIDA, "Alimentos", "2026-03-01T15:00:00Z", 20));

    private EstadisticasDonaciones estadisticas() {
        return EstadisticasDonaciones.de(resumenes, YearMonth.of(2026, 12), zona, 6);
    }

    @Test
    void cuentaDonacionesYBienes() {
        assertThat(estadisticas().total()).isEqualTo(4);
        assertThat(estadisticas().bienes()).isEqualTo(174);
    }

    @Test
    void porMesCubreLosUltimosSeisMesesConCerosYDejaAfueraLoAnterior() {
        assertThat(estadisticas().porMes()).containsExactly(
                new Conteo("2026-07", 0), new Conteo("2026-08", 0), new Conteo("2026-09", 1),
                new Conteo("2026-10", 0), new Conteo("2026-11", 1), new Conteo("2026-12", 1));
    }

    @Test
    void elMesSeCalculaEnLaHoraArgentina() {
        // 1/12 a las 01:00 UTC todavía es 30/11 en Buenos Aires.
        EstadisticasDonaciones e = EstadisticasDonaciones.de(
                List.of(r(ENTREGADA, "Alimentos", "2026-12-01T01:00:00Z", 1)), YearMonth.of(2026, 12), zona, 2);
        assertThat(e.porMes()).containsExactly(new Conteo("2026-11", 1), new Conteo("2026-12", 0));
    }

    @Test
    void porEstadoSigueElOrdenDelCircuitoYOmiteLosVacios() {
        assertThat(estadisticas().porEstado()).containsExactly(
                new Conteo("EN_DEPOSITO", 1), new Conteo("ENTREGADA", 2), new Conteo("VENCIDA", 1));
    }

    @Test
    void porCategoriaVaDeMayorAMenor() {
        assertThat(estadisticas().porCategoria()).containsExactly(new Conteo("Alimentos", 3), new Conteo("Mobiliario", 1));
    }
}
