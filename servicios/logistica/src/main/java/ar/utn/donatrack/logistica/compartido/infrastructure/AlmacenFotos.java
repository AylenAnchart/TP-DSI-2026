package ar.utn.donatrack.logistica.compartido.infrastructure;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import ar.utn.donatrack.soporte.archivos.FormatoImagen;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Fotos de las entregas recibidas. En producción: object storage (S3/GCS) + CDN. */
@Component
public class AlmacenFotos {

    private static final long MAXIMO_BYTES = 5 * 1024 * 1024;
    private final Path directorio;

    AlmacenFotos(@Value("${donatrack.fotos.directorio:./data/logistica/fotos}") String directorio) throws IOException {
        this.directorio = Files.createDirectories(Path.of(directorio)).toAbsolutePath().normalize();
    }

    private record Validado(byte[] contenido, FormatoImagen formato) {
    }

    public List<String> guardar(List<MultipartFile> archivos) {
        List<String> urls = new ArrayList<>();
        if (archivos == null) {
            return urls;
        }
        List<Validado> validados = new ArrayList<>();
        for (MultipartFile a : archivos) {
            if (a == null || a.isEmpty()) {
                continue;
            }
            if (a.getSize() > MAXIMO_BYTES) {
                throw new ReglaDeNegocioException("Cada imagen debe pesar menos de 5 MB");
            }
            byte[] contenido;
            try {
                contenido = a.getBytes();
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo leer la imagen", e);
            }
            // El formato lo decide el CONTENIDO (magic bytes), no el Content-Type que declara el cliente.
            FormatoImagen formato = FormatoImagen.detectar(contenido)
                    .orElseThrow(() -> new ReglaDeNegocioException("El archivo no es una imagen JPG, PNG o WEBP"));
            validados.add(new Validado(contenido, formato));
        }
        // Se escribe recién cuando TODAS son válidas: una foto falsa no deja publicadas a las anteriores.
        for (Validado v : validados) {
            String nombre = UUID.randomUUID() + v.formato().extension();
            try {
                Files.write(directorio.resolve(nombre), v.contenido());
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo guardar la imagen", e);
            }
            urls.add("/api/fotos/" + nombre);
        }
        return urls;
    }

    /**
     * Usado por los datos demo: una ilustración de la entrega (cajas, camión y la entidad) con el rótulo de lo
     * entregado. El texto se escapa: un SVG abierto directamente ejecuta los scripts que contenga.
     */
    public String guardarSvg(String nombre, String texto, String color) {
        String rotulo = escaparXml(texto);
        String tinte = color.matches("#[0-9a-fA-F]{6}") ? color : "#0f766e";
        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="640" height="420" viewBox="0 0 640 420">
                  <title>Entrega de %2$s</title>
                  <defs>
                    <linearGradient id="fondo" x1="0" y1="0" x2="1" y2="1">
                      <stop offset="0" stop-color="%1$s"/><stop offset="1" stop-color="#0f172a" stop-opacity=".85"/>
                    </linearGradient>
                  </defs>
                  <rect width="640" height="420" fill="url(#fondo)"/>
                  <circle cx="520" cy="80" r="140" fill="#ffffff" opacity=".08"/>
                  <circle cx="90" cy="360" r="120" fill="#ffffff" opacity=".06"/>
                  <rect x="0" y="300" width="640" height="120" fill="#000000" opacity=".12"/>
                  <path d="M40 300h560" stroke="#ffffff" stroke-opacity=".35" stroke-width="3" stroke-dasharray="14 12"/>
                  <g transform="translate(70 180)">
                    <rect x="0" y="40" width="80" height="80" rx="6" fill="#fdba74" stroke="#9a3412" stroke-width="3"/>
                    <rect x="70" y="64" width="64" height="56" rx="6" fill="#fed7aa" stroke="#9a3412" stroke-width="3"/>
                    <rect x="20" y="0" width="66" height="44" rx="6" fill="#ffedd5" stroke="#9a3412" stroke-width="3"/>
                    <path d="M53 34s-12-7-12-15a6.5 6.5 0 0 1 12-3 6.5 6.5 0 0 1 12 3c0 8-12 15-12 15z" fill="#e11d48"/>
                  </g>
                  <g transform="translate(250 210)">
                    <rect x="0" y="0" width="130" height="70" rx="8" fill="#ffffff"/>
                    <path d="M130 18h38l24 28v24h-62z" fill="#e2e8f0"/>
                    <circle cx="34" cy="76" r="14" fill="#1e293b"/><circle cx="34" cy="76" r="6" fill="#e2e8f0"/>
                    <circle cx="156" cy="76" r="14" fill="#1e293b"/><circle cx="156" cy="76" r="6" fill="#e2e8f0"/>
                    <text x="65" y="42" font-family="system-ui, sans-serif" font-weight="800" font-size="17" text-anchor="middle" fill="%1$s">DonaTrack</text>
                  </g>
                  <g transform="translate(480 150)">
                    <path d="M0 50 L50 14 L100 50 V150 H0 Z" fill="#ffffff"/>
                    <rect x="38" y="100" width="24" height="50" rx="3" fill="%1$s"/>
                    <rect x="12" y="66" width="20" height="18" rx="2" fill="#e2e8f0"/>
                    <rect x="68" y="66" width="20" height="18" rx="2" fill="#e2e8f0"/>
                  </g>
                  <rect x="40" y="340" width="560" height="56" rx="28" fill="#ffffff" opacity=".95"/>
                  <text x="320" y="377" font-family="system-ui, sans-serif" font-weight="700" font-size="24" text-anchor="middle" fill="#0f172a">%2$s</text>
                </svg>""".formatted(tinte, rotulo);
        try {
            Files.writeString(directorio.resolve(nombre), svg, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        return "/api/fotos/" + nombre;
    }

    private static String escaparXml(String texto) {
        return texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    public Path resolver(String nombre) {
        Path p = directorio.resolve(nombre).normalize();
        if (!p.startsWith(directorio) || !Files.isRegularFile(p)) {
            throw new ReglaDeNegocioException("Imagen inexistente");
        }
        return p;
    }
}
