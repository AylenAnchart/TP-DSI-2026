package ar.utn.donatrack.donaciones.donaciones.application;

import ar.utn.donatrack.contratos.errores.OperacionNoPermitidaException;
import ar.utn.donatrack.donaciones.EnMemoria;
import ar.utn.donatrack.donaciones.compartido.application.Solicitante;
import ar.utn.donatrack.donaciones.donaciones.domain.FiltroDonaciones;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Cada actor ve las estadísticas de lo suyo, con la misma regla que el listado de donaciones. */
class ConsultarEstadisticasTest {

    private final EnMemoria.Donaciones donaciones = new EnMemoria.Donaciones();
    private final ConsultarEstadisticas consultar = new ConsultarEstadisticas(donaciones,
            Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"), ZoneId.of("America/Argentina/Buenos_Aires")));
    private final UUID referencia = UUID.randomUUID();

    @Test
    void laAdministracionVeTodo() {
        consultar.ejecutar(new Solicitante("admin", "ADMIN", null));

        assertThat(donaciones.ultimoFiltroResumen).isEqualTo(FiltroDonaciones.ninguno());
    }

    @Test
    void elDonanteSoloVeLoQueDono() {
        consultar.ejecutar(new Solicitante("ana", "DONANTE", referencia));

        assertThat(donaciones.ultimoFiltroResumen.donanteId()).isEqualTo(referencia);
        assertThat(donaciones.ultimoFiltroResumen.entidadId()).isNull();
    }

    @Test
    void laEntidadSoloVeLoQueLeAsignaron() {
        consultar.ejecutar(new Solicitante("hogar", "BENEFICIARIA", referencia));

        assertThat(donaciones.ultimoFiltroResumen.entidadId()).isEqualTo(referencia);
        assertThat(donaciones.ultimoFiltroResumen.donanteId()).isNull();
    }

    @Test
    void otrosRolesNoPueden() {
        assertThatThrownBy(() -> consultar.ejecutar(new Solicitante("chofer", "CHOFER", null)))
                .isInstanceOf(OperacionNoPermitidaException.class);
    }

    @Test
    void cubreLosUltimosSeisMesesHastaElActual() {
        assertThat(consultar.ejecutar(new Solicitante("admin", "ADMIN", null)).porMes())
                .hasSize(6).last().satisfies(c -> assertThat(c.clave()).isEqualTo("2026-12"));
    }
}
