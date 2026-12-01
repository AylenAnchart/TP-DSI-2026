package ar.utn.donatrack.donaciones.compartido.infrastructure;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import ar.utn.donatrack.soporte.archivos.FormatoImagen;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** Almacenamiento local de fotos de bienes. En la nube se reemplaza por un object storage (S3/GCS). */
@Component
public class AlmacenFotos {

    private static final long MAXIMO_BYTES = 5 * 1024 * 1024;
    private final Path directorio;

    AlmacenFotos(@Value("${donatrack.fotos.directorio:./data/donaciones/fotos}") String directorio) throws IOException {
        this.directorio = Files.createDirectories(Path.of(directorio)).toAbsolutePath().normalize();
    }

    /** El formato se decide por el CONTENIDO (magic bytes), no por el Content-Type que declara el cliente. */
    public String guardar(MultipartFile archivo) {
        if (archivo.getSize() > MAXIMO_BYTES) {
            throw new ReglaDeNegocioException("La imagen supera los 5 MB");
        }
        byte[] contenido;
        try {
            contenido = archivo.getBytes();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la imagen", e);
        }
        FormatoImagen formato = FormatoImagen.detectar(contenido)
                .orElseThrow(() -> new ReglaDeNegocioException("El archivo no es una imagen JPG, PNG o WEBP"));
        String nombre = UUID.randomUUID() + formato.extension();
        try {
            Files.write(directorio.resolve(nombre), contenido);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen", e);
        }
        return nombre;
    }

    /** Resuelve el archivo evitando path traversal ("../../etc/passwd"). */
    public Path resolver(String nombre) {
        Path p = directorio.resolve(nombre).normalize();
        if (!p.startsWith(directorio) || !Files.isRegularFile(p)) {
            throw new ReglaDeNegocioException("Imagen inexistente");
        }
        return p;
    }
}
