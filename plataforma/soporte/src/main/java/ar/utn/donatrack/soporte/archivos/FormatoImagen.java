package ar.utn.donatrack.soporte.archivos;

import java.util.Arrays;
import java.util.Optional;

/**
 * Formatos de imagen admitidos, reconocidos por su CONTENIDO (magic bytes) y no por el Content-Type que
 * declara el cliente: ese encabezado lo controla quien sube el archivo y no prueba nada.
 */
public enum FormatoImagen {

    PNG(".png", "image/png"),
    JPEG(".jpg", "image/jpeg"),
    WEBP(".webp", "image/webp");

    /** Bytes necesarios para reconocer cualquiera de los formatos. */
    public static final int CABECERA = 12;

    private static final byte[] FIRMA_PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] FIRMA_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] RIFF = {'R', 'I', 'F', 'F'};
    private static final byte[] WEBP_ID = {'W', 'E', 'B', 'P'};

    private final String extension;
    private final String tipoMime;

    FormatoImagen(String extension, String tipoMime) {
        this.extension = extension;
        this.tipoMime = tipoMime;
    }

    public String extension() { return extension; }
    public String tipoMime() { return tipoMime; }

    /** @param cabecera los primeros bytes del archivo (al menos {@link #CABECERA} para reconocer WEBP) */
    public static Optional<FormatoImagen> detectar(byte[] cabecera) {
        if (empiezaCon(cabecera, 0, FIRMA_PNG)) return Optional.of(PNG);
        if (empiezaCon(cabecera, 0, FIRMA_JPEG)) return Optional.of(JPEG);
        if (empiezaCon(cabecera, 0, RIFF) && empiezaCon(cabecera, 8, WEBP_ID)) return Optional.of(WEBP);
        return Optional.empty();
    }

    private static boolean empiezaCon(byte[] datos, int desde, byte[] firma) {
        return datos.length >= desde + firma.length
                && Arrays.equals(datos, desde, desde + firma.length, firma, 0, firma.length);
    }
}
