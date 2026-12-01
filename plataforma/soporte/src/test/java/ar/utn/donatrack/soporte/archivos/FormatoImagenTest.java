package ar.utn.donatrack.soporte.archivos;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Informe de pruebas (problema 2): las fotos se validaban con el Content-Type que manda el cliente, así que
 * un texto con "&lt;script&gt;" declarado como image/png se aceptaba y quedaba publicado. Ahora manda el contenido.
 */
class FormatoImagenTest {

    private static byte[] bytes(int... b) {
        byte[] r = new byte[Math.max(b.length, 16)];
        for (int i = 0; i < b.length; i++) r[i] = (byte) b[i];
        return r;
    }

    @Test
    void reconoceLasImagenesPorSusPrimerosBytes() {
        assertThat(FormatoImagen.detectar(bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A))).contains(FormatoImagen.PNG);
        assertThat(FormatoImagen.detectar(bytes(0xFF, 0xD8, 0xFF, 0xE0))).contains(FormatoImagen.JPEG);
        assertThat(FormatoImagen.detectar(bytes('R', 'I', 'F', 'F', 1, 2, 3, 4, 'W', 'E', 'B', 'P'))).contains(FormatoImagen.WEBP);
        assertThat(FormatoImagen.PNG.extension()).isEqualTo(".png");
    }

    @Test
    void unTextoDisfrazadoDeImagenNoEsUnaImagen() {
        byte[] script = "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8);
        assertThat(FormatoImagen.detectar(script)).isEmpty();
    }

    @Test
    void otrosFormatosOArchivosCortosTampoco() {
        assertThat(FormatoImagen.detectar(bytes('G', 'I', 'F', '8', '9', 'a'))).isEmpty();          // GIF: no admitido
        assertThat(FormatoImagen.detectar(bytes('R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'A', 'V', 'E'))).isEmpty(); // RIFF de audio
        assertThat(FormatoImagen.detectar(new byte[]{(byte) 0x89, 'P'})).isEmpty();
        assertThat(FormatoImagen.detectar(new byte[0])).isEmpty();
    }
}
