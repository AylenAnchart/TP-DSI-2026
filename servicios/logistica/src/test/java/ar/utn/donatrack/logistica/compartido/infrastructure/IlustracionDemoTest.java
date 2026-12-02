package ar.utn.donatrack.logistica.compartido.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Entrega final: las fotos de las entregas demo son ilustraciones SVG. Un SVG abierto directamente ejecuta los
 * scripts que contenga, así que el texto se escapa siempre, aunque hoy sólo venga de los datos demo.
 */
class IlustracionDemoTest {

    @TempDir
    Path directorio;

    private String generar(String texto) throws Exception {
        AlmacenFotos fotos = new AlmacenFotos(directorio.toString());
        String url = fotos.guardarSvg("demo.svg", texto, "#2563eb");
        assertThat(url).isEqualTo("/api/fotos/demo.svg");
        return Files.readString(directorio.resolve("demo.svg"), StandardCharsets.UTF_8);
    }

    @Test
    void esUnaEscenaConElRotuloYElColorDeLaEntrega() throws Exception {
        String svg = generar("Frazadas");

        assertThat(svg).startsWith("<svg").contains("Frazadas", "#2563eb", "<title>");
    }

    @Test
    void elTextoSeEscapa() throws Exception {
        String svg = generar("Lápices & <script>alert(1)</script>");

        assertThat(svg).contains("Lápices &amp; &lt;script&gt;").doesNotContain("<script>");
    }
}
