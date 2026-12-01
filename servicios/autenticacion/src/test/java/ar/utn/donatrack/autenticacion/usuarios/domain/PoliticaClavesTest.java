package ar.utn.donatrack.autenticacion.usuarios.domain;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PoliticaClavesTest {

    /**
     * Pruebas exploratorias: con más de 72 bytes, BCrypt devolvía "password cannot be more than 72 bytes" (en
     * inglés y técnico) al registrarse. El límite es de bytes: la ñ y las letras con tilde cuentan doble.
     */
    @org.junit.jupiter.api.Test
    void unaClaveDeMasDe72BytesSeRechazaConUnMensajeClaro() {
        org.assertj.core.api.Assertions.assertThatCode(() -> PoliticaClaves.validar("a1" + "b".repeat(70))).doesNotThrowAnyException(); // 72
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> PoliticaClaves.validar("a1" + "b".repeat(71)))           // 73
                .isInstanceOf(ar.utn.donatrack.contratos.errores.ReglaDeNegocioException.class)
                .hasMessageContaining("72").hasMessageContaining("tilde");
        // 40 caracteres, pero 74 bytes (34 "ñ"): también excede.
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> PoliticaClaves.validar("a1abcd" + "ñ".repeat(34)))
                .isInstanceOf(ar.utn.donatrack.contratos.errores.ReglaDeNegocioException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"corta1", "sinnumeros", "12345678", ""})
    void rechazaClavesDebiles(String clave) {
        assertThatThrownBy(() -> PoliticaClaves.validar(clave)).isInstanceOf(ReglaDeNegocioException.class);
    }

    @Test
    void aceptaUnaClaveConLetrasYNumerosDe8OMas() {
        assertThatCode(() -> PoliticaClaves.validar("Donar2026")).doesNotThrowAnyException();
    }
}
