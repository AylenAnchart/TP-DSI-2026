package ar.utn.donatrack.donaciones.beneficiarias;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import ar.utn.donatrack.donaciones.EnMemoria;
import ar.utn.donatrack.donaciones.beneficiarias.application.DarDeBajaEntidad;
import ar.utn.donatrack.donaciones.beneficiarias.domain.EntidadBeneficiaria;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static ar.utn.donatrack.donaciones.Fixtures.AHORA;
import static ar.utn.donatrack.donaciones.Fixtures.direccion;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas exploratorias: una entidad dada de baja con entregas en curso seguía entrando en la planificación de
 * rutas. Decisión del equipo: la baja se rechaza hasta que esas donaciones se reasignen o se devuelvan al depósito.
 */
class BajaDeEntidadConEntregasTest {

    private final EnMemoria.Entidades entidades = new EnMemoria.Entidades();
    private final EnMemoria.CuentasFalsas cuentas = new EnMemoria.CuentasFalsas();
    private final EntidadBeneficiaria comedor = EntidadBeneficiaria.registrar(UUID.randomUUID(), "Comedor", direccion(),
            "+54 11 1", List.of("comedor@mail.com"), AHORA);

    @Test
    void conEntregasEnCursoLaBajaSeRechazaYNoCambiaNada() {
        entidades.guardar(comedor);

        assertThatThrownBy(() -> new DarDeBajaEntidad(entidades, new EnMemoria.Necesidades(), cuentas, id -> 2)
                .ejecutar(comedor.id()))
                .isInstanceOf(ReglaDeNegocioException.class)
                .hasMessageContaining("2 entregas en curso");

        assertThat(entidades.buscar(comedor.id()).orElseThrow().activa()).isTrue();
        assertThat(cuentas.bajas).isEmpty();
    }

    @Test
    void conUnaSolaEntregaElMensajeVaEnSingular() {
        entidades.guardar(comedor);

        assertThatThrownBy(() -> new DarDeBajaEntidad(entidades, new EnMemoria.Necesidades(), cuentas, id -> 1)
                .ejecutar(comedor.id()))
                .hasMessageContaining("1 entrega en curso");
    }

    @Test
    void sinEntregasEnCursoLaBajaProcede() {
        entidades.guardar(comedor);

        new DarDeBajaEntidad(entidades, new EnMemoria.Necesidades(), cuentas, id -> 0).ejecutar(comedor.id());

        assertThat(entidades.buscar(comedor.id()).orElseThrow().activa()).isFalse();
    }
}
