package ar.utn.donatrack.donaciones.donaciones.application;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Informe de pruebas (problema 14): "10 unidades de Sillas, 8 unidades de Frazadas ya viaja". Con el bien como
 * sujeto la concordancia falla incluso con uno solo ("100 paquetes ... ya viaja").
 */
class AvisoInicioDeRutaTest {

    @Test
    void unaSolaDonacionVaEnSingular() {
        var aviso = RegistrarInicioDeRuta.avisoDonante("Ana", List.of("100 paquetes de Fideos secos"), "AE123BC", "http://seg");

        assertThat(aviso.asunto()).isEqualTo("Tu donación salió hacia su destino");
        assertThat(aviso.mensaje()).startsWith("¡Gracias Ana! Tu donación (100 paquetes de Fideos secos) ya viaja en el camión AE123BC.");
    }

    @Test
    void variasDonacionesVanEnPlural() {
        var aviso = RegistrarInicioDeRuta.avisoDonante("Ana",
                List.of("10 unidades de Sillas", "8 unidades de Frazadas"), "AE123BC", "http://seg");

        assertThat(aviso.asunto()).isEqualTo("Tus donaciones salieron hacia su destino");
        assertThat(aviso.mensaje()).contains("Tus donaciones (10 unidades de Sillas y 8 unidades de Frazadas) ya viajan");
    }
}
