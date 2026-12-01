package ar.utn.donatrack.donaciones.compartido.infrastructure;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Informe de pruebas (problema 2): POST /api/fotos aceptaba cualquier contenido declarado como imagen. */
class AlmacenFotosTest {

    @TempDir
    Path dir;

    private static final byte[] JPEG_MINIMO = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F', 0, 1};

    @Test
    void rechazaUnTextoQueDiceSerImagen() throws Exception {
        AlmacenFotos almacen = new AlmacenFotos(dir.toString());
        MockMultipartFile falso = new MockMultipartFile("foto", "foto.webp", "image/webp",
                "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> almacen.guardar(falso)).isInstanceOf(ReglaDeNegocioException.class);
        try (var archivos = Files.list(dir)) {
            assertThat(archivos).isEmpty();
        }
    }

    @Test
    void guardaUnaImagenRealConLaExtensionDeSuContenido() throws Exception {
        AlmacenFotos almacen = new AlmacenFotos(dir.toString());
        MockMultipartFile jpeg = new MockMultipartFile("foto", "foto.png", "image/png", JPEG_MINIMO);

        assertThat(almacen.guardar(jpeg)).endsWith(".jpg");
    }
}
