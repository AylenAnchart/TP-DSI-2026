package ar.utn.donatrack.soporte.web;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas exploratorias: los errores por campo salían con el mensaje por defecto de Bean Validation, en inglés
 * ("size must be between 0 and 255", "must not be blank"), y el front los muestra tal cual junto a cada campo.
 * Se prueba con el idioma del sistema en inglés, que es el caso en el que aparecía.
 */
class MensajesDeValidacionTest {

    record Pedido(@NotBlank String nombre, @Size(max = 5) String codigo, @Email String email, @NotNull Integer edad,
                  @NotEmpty List<String> emails, @Positive int cantidad) {
    }

    @Test
    void losMensajesPorCampoEstanEnCastellano() {
        Locale anterior = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        try (var fabrica = Validation.buildDefaultValidatorFactory()) {
            Validator validador = fabrica.getValidator();
            Map<String, String> mensajes = validador.validate(new Pedido(" ", "123456", "no-es-email", null, List.of(), 0))
                    .stream().collect(Collectors.toMap(v -> v.getPropertyPath().toString(), ConstraintViolation::getMessage));

            assertThat(mensajes).containsExactlyInAnyOrderEntriesOf(Map.of(
                    "nombre", "Es obligatorio",
                    "codigo", "Debe tener como máximo 5 caracteres",
                    "email", "No es un email válido",
                    "edad", "Es obligatorio",
                    "emails", "Indicá al menos uno",
                    "cantidad", "Debe ser mayor a cero"));
        } finally {
            Locale.setDefault(anterior);
        }
    }
}
