package ar.utn.donatrack.front.web;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Entrega final: escalado de las barras de los gráficos y nombre corto del mes. */
class FormatoGraficosTest {

    private final Formato fmt = new Formato();
    private final List<Map<String, Object>> conteos = List.of(Map.of("cantidad", 8), Map.of("cantidad", 2), Map.of("cantidad", 0));

    @Test
    void laBarraMasAltaOcupaTodoYLasDemasSonProporcionales() {
        assertThat(fmt.proporcion(8, conteos)).isEqualTo(100);
        assertThat(fmt.proporcion(2, conteos)).isEqualTo(25);
    }

    @Test
    void unValorChicoPeroPositivoSeVeYUnCeroNo() {
        List<Map<String, Object>> muchos = List.of(Map.of("cantidad", 1000), Map.of("cantidad", 1));
        assertThat(fmt.proporcion(1, muchos)).isEqualTo(3);
        assertThat(fmt.proporcion(0, conteos)).isZero();
    }

    @Test
    void sinDatosNoDividepor0() {
        assertThat(fmt.proporcion(0, List.of(Map.of("cantidad", 0)))).isZero();
    }

    @Test
    void cadaCategoriaDelCatalogoTieneSuIconoYLasNuevasUnGenerico() {
        assertThat(fmt.iconoCategoria("Alimentos")).isEqualTo("alimentos");
        assertThat(fmt.iconoCategoria("Abrigo y descanso")).isEqualTo("abrigo");
        assertThat(fmt.iconoCategoria("Útiles escolares")).isEqualTo("utiles");
        assertThat(fmt.iconoCategoria("Higiene")).isEqualTo("higiene");
        assertThat(fmt.iconoCategoria("Electrodomésticos")).isEqualTo("paquete");
        assertThat(fmt.iconoCategoria(null)).isEqualTo("paquete");
    }

    @Test
    void elMesCortoEsEnCastellano() {
        assertThat(fmt.mesCorto("2026-07")).isEqualTo("jul");
        assertThat(fmt.mesCorto("2026-12")).isEqualTo("dic");
    }
}
