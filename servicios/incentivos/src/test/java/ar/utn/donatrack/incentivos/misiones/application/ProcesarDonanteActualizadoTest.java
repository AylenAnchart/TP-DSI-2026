package ar.utn.donatrack.incentivos.misiones.application;

import ar.utn.donatrack.contratos.eventos.EventosDonaciones;
import ar.utn.donatrack.contratos.notificaciones.MedioNotificacion;
import ar.utn.donatrack.incentivos.misiones.domain.PerfilDonante;
import ar.utn.donatrack.incentivos.misiones.domain.Repositorios;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Informe de pruebas (problema 11): un cambio de nombre por CSV no llegaba a Incentivos y el ranking seguía con
 * el nombre viejo. Lo mismo con el contacto: los avisos de misión cumplida seguían yendo al teléfono anterior.
 */
class ProcesarDonanteActualizadoTest {

    private final Map<UUID, PerfilDonante> guardados = new HashMap<>();
    private final Repositorios.PerfilRepositorio perfiles = new Repositorios.PerfilRepositorio() {
        public Optional<PerfilDonante> buscar(UUID id) { return Optional.ofNullable(guardados.get(id)); }
        public List<PerfilDonante> buscarTodos(List<UUID> ids) { return ids.stream().map(guardados::get).toList(); }
        public void guardar(PerfilDonante p) { guardados.put(p.donanteId(), p); }
    };
    private final ProcesarDonanteActualizado procesar = new ProcesarDonanteActualizado(perfiles);

    private static EventosDonaciones.DonanteActualizado actualizado(UUID id, String nombre, String telefono) {
        return new EventosDonaciones.DonanteActualizado(new EventosDonaciones.DonanteResumen(id, nombre, "ana@mail.com",
                telefono, null, MedioNotificacion.EMAIL, true, false), Instant.parse("2026-11-30T12:00:00Z"));
    }

    @Test
    void elPerfilTomaElNombreYElContactoNuevos() {
        UUID ana = UUID.randomUUID();
        perfiles.guardar(PerfilDonante.nuevo(ana, "Ana Pérez", "ana@mail.com", "+54 11 1111-1111", null,
                MedioNotificacion.EMAIL, true, false, Instant.parse("2026-07-01T00:00:00Z")));

        procesar.ejecutar(actualizado(ana, "Ana Pérez Actualizada", "+54 11 2222-2222"));

        assertThat(guardados.get(ana).nombre()).isEqualTo("Ana Pérez Actualizada");
        assertThat(guardados.get(ana).telefono()).isEqualTo("+54 11 2222-2222");
    }

    @Test
    void sinPerfilNoHayNadaQueActualizar() {
        // Quien nunca donó no tiene perfil de incentivos: se crea con su primera donación, con los datos de ese momento.
        procesar.ejecutar(actualizado(UUID.randomUUID(), "Nadie", null));

        assertThat(guardados).isEmpty();
    }
}
