package ar.utn.donatrack.donaciones.donaciones.domain;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import ar.utn.donatrack.donaciones.compartido.domain.Cantidades;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BienTest {

    /** Mismo tope que una necesidad: una donación no puede declarar más unidades de las que alguien podría pedir. */
    @Test
    void laCantidadDeUnBienTieneUnTope() {
        assertThat(new Bien("Fideos", Cantidades.MAXIMA, null).cantidad()).isEqualTo(Cantidades.MAXIMA);
        assertThatThrownBy(() -> new Bien("Fideos", Cantidades.MAXIMA + 1, null))
                .isInstanceOf(ReglaDeNegocioException.class)
                .hasMessageContaining("1.000.000");
    }
}
