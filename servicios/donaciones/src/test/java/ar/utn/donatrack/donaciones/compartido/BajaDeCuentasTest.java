package ar.utn.donatrack.donaciones.compartido;

import ar.utn.donatrack.contratos.notificaciones.MedioNotificacion;
import ar.utn.donatrack.donaciones.EnMemoria;
import ar.utn.donatrack.donaciones.beneficiarias.application.DarDeBajaEntidad;
import ar.utn.donatrack.donaciones.beneficiarias.domain.EntidadBeneficiaria;
import ar.utn.donatrack.donaciones.donantes.application.DarDeBajaDonante;
import ar.utn.donatrack.donaciones.donantes.domain.Documento;
import ar.utn.donatrack.donaciones.donantes.domain.Genero;
import ar.utn.donatrack.donaciones.donantes.domain.MediosContacto;
import ar.utn.donatrack.donaciones.donantes.domain.PersonaHumana;
import ar.utn.donatrack.donaciones.donantes.domain.TipoDocumento;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static ar.utn.donatrack.donaciones.Fixtures.AHORA;
import static ar.utn.donatrack.donaciones.Fixtures.direccion;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas exploratorias: un donante o una entidad dados de baja seguían pudiendo iniciar sesión, porque la
 * baja no llegaba a Autenticación. Ahora la baja pide también la de sus cuentas (por referencia).
 */
class BajaDeCuentasTest {

    private final EnMemoria.CuentasFalsas cuentas = new EnMemoria.CuentasFalsas();

    @Test
    void darDeBajaAUnDonanteDaDeBajaSusCuentas() {
        EnMemoria.Donantes donantes = new EnMemoria.Donantes();
        PersonaHumana ana = PersonaHumana.registrar(UUID.randomUUID(), "Ana", "Pérez", 34,
                new Documento(TipoDocumento.DNI, "30123456"), Genero.FEMENINO, direccion(),
                new MediosContacto("ana@mail.com", null, null, MedioNotificacion.EMAIL), AHORA);
        donantes.guardar(ana);

        new DarDeBajaDonante(donantes, cuentas).ejecutar(ana.id());

        assertThat(donantes.buscar(ana.id()).orElseThrow().activo()).isFalse();
        assertThat(cuentas.bajas).containsExactly(ana.id().toString());
    }

    @Test
    void darDeBajaAUnaEntidadDaDeBajaSusCuentas() {
        EnMemoria.Entidades entidades = new EnMemoria.Entidades();
        EntidadBeneficiaria comedor = EntidadBeneficiaria.registrar(UUID.randomUUID(), "Comedor", direccion(), "+54 11 1",
                List.of("comedor@mail.com", "direccion@mail.com"), AHORA);
        entidades.guardar(comedor);

        new DarDeBajaEntidad(entidades, new EnMemoria.Necesidades(), cuentas, id -> 0).ejecutar(comedor.id());

        assertThat(cuentas.bajas).containsExactly(comedor.id().toString());
    }
}
