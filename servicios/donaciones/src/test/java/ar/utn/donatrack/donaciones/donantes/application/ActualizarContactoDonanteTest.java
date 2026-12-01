package ar.utn.donatrack.donaciones.donantes.application;

import ar.utn.donatrack.contratos.eventos.EventosDonaciones;
import ar.utn.donatrack.contratos.notificaciones.MedioNotificacion;
import ar.utn.donatrack.donaciones.EnMemoria;
import ar.utn.donatrack.donaciones.compartido.application.Solicitante;
import ar.utn.donatrack.donaciones.donantes.domain.Documento;
import ar.utn.donatrack.donaciones.donantes.domain.Genero;
import ar.utn.donatrack.donaciones.donantes.domain.MediosContacto;
import ar.utn.donatrack.donaciones.donantes.domain.PersonaHumana;
import ar.utn.donatrack.donaciones.donantes.domain.TipoDocumento;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static ar.utn.donatrack.donaciones.Fixtures.AHORA;
import static ar.utn.donatrack.donaciones.Fixtures.direccion;
import static org.assertj.core.api.Assertions.assertThat;

/** Informe de pruebas (problema 11): el contacto nuevo tiene que llegar a Incentivos (avisos de misión cumplida). */
class ActualizarContactoDonanteTest {

    private final EnMemoria.Donantes donantes = new EnMemoria.Donantes();
    private final EnMemoria.EventosFalsos eventos = new EnMemoria.EventosFalsos();

    @Test
    void elContactoActualizadoSeAvisaAIncentivos() {
        PersonaHumana ana = PersonaHumana.registrar(UUID.randomUUID(), "Ana", "Pérez", 34,
                new Documento(TipoDocumento.DNI, "30123456"), Genero.FEMENINO, direccion(),
                new MediosContacto("ana@mail.com", "+54 11 1111-1111", null, MedioNotificacion.EMAIL), AHORA);
        donantes.guardar(ana);

        new ActualizarContactoDonante(donantes, eventos, java.time.Clock.fixed(AHORA, java.time.ZoneOffset.UTC)).ejecutar(ana.id(),
                new MediosContacto("ana@mail.com", "+54 11 2222-2222", "+54 9 11 2222-2222", MedioNotificacion.WHATSAPP),
                null, new Solicitante("admin", "ADMIN", null));

        assertThat(eventos.publicados).singleElement()
                .isInstanceOfSatisfying(EventosDonaciones.DonanteActualizado.class, e -> {
                    assertThat(e.donante().id()).isEqualTo(ana.id());
                    assertThat(e.donante().whatsapp()).isEqualTo("+54 9 11 2222-2222");
                    assertThat(e.donante().medioPreferido()).isEqualTo(MedioNotificacion.WHATSAPP);
                });
    }
}
