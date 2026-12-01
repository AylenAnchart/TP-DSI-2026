package ar.utn.donatrack.contratos;

import ar.utn.donatrack.contratos.eventos.EventosDonaciones;
import ar.utn.donatrack.contratos.eventos.EventosLogistica;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Hallazgo en la verificación en vivo: un evento nuevo (DonanteActualizado) no estaba en el registro y el outbox
 * fallaba con "Sin tipo lógico en TiposMensaje", haciendo FALLIDA una importación entera. Los tests unitarios no
 * lo veían porque usan un publicador falso. Este test hace imposible olvidarse de registrar un evento.
 */
class TiposMensajeTest {

    /** Valores que viajan DENTRO de un evento: no se publican solos. */
    private static final Set<Class<?>> NO_SON_EVENTOS = Set.of(EventosDonaciones.DonanteResumen.class);

    @Test
    void todoEventoDeLosContratosTieneTipoLogicoRegistrado() {
        List<Class<?>> eventos = Stream.of(EventosDonaciones.class, EventosLogistica.class)
                .flatMap(c -> Arrays.stream(c.getDeclaredClasses()))
                .filter(Class::isRecord)
                .filter(c -> !NO_SON_EVENTOS.contains(c))
                .toList();

        assertThat(eventos).isNotEmpty();
        assertThat(TiposMensaje.TODOS.values()).containsAll(eventos);
    }

    @Test
    void cadaTipoLogicoEsUnico() {
        assertThat(Set.copyOf(TiposMensaje.TODOS.values())).hasSameSizeAs(TiposMensaje.TODOS.values());
    }
}
