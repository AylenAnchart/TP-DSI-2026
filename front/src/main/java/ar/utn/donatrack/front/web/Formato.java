package ar.utn.donatrack.front.web;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;

/**
 * Helper de presentación disponible en las vistas como {@code @fmt}. Los datos llegan como JSON
 * (fechas ISO-8601 en texto): acá se formatean para humanos en zona horaria argentina.
 */
@Component("fmt")
public class Formato {

    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMM yyyy", Locale.forLanguageTag("es-AR"));

    private static final Map<String, String> CLASE_ESTADO = Map.ofEntries(
            Map.entry("EN_DEPOSITO", "neutro"), Map.entry("ASIGNADA", "info"), Map.entry("LISTA_PARA_ENTREGAR", "info"),
            Map.entry("EN_TRASLADO", "aviso"), Map.entry("ENTREGADA", "exito"), Map.entry("ENTREGA_FALLIDA", "error"),
            Map.entry("VENCIDA", "error"), Map.entry("PENDIENTE", "neutro"), Map.entry("EN_PLANIFICACION", "info"),
            Map.entry("PLANIFICADA", "info"), Map.entry("NO_RECIBIDA", "error"), Map.entry("CANCELADA", "neutro"),
            Map.entry("EN_CURSO", "aviso"), Map.entry("FINALIZADA", "exito"), Map.entry("ENVIADA", "exito"),
            Map.entry("FALLIDA", "error"), Map.entry("COMPLETADA", "exito"), Map.entry("BLOQUEADA", "neutro"),
            Map.entry("FINALIZADA_IMPORT", "exito"));

    private static final Map<String, String> ETIQUETA_ESTADO = Map.ofEntries(
            Map.entry("EN_DEPOSITO", "En depósito"), Map.entry("ASIGNADA", "Asignación realizada"),
            Map.entry("LISTA_PARA_ENTREGAR", "Lista para entregar"), Map.entry("EN_TRASLADO", "En traslado"),
            Map.entry("ENTREGADA", "Entregada"), Map.entry("ENTREGA_FALLIDA", "Entrega fallida"),
            Map.entry("VENCIDA", "Vencida"), Map.entry("PENDIENTE", "Pendiente"),
            Map.entry("EN_PLANIFICACION", "En planificación"), Map.entry("PLANIFICADA", "Planificada"),
            Map.entry("NO_RECIBIDA", "No recibida"), Map.entry("CANCELADA", "Cancelada"),
            Map.entry("EN_CURSO", "En curso"), Map.entry("FINALIZADA", "Finalizada"),
            Map.entry("COMPLETADA", "Completada"), Map.entry("BLOQUEADA", "Bloqueada"));

    /** Fecha de hoy en Argentina, para documentos emitidos (constancias). */
    public String hoy() {
        return LocalDate.now(ZONA).format(FECHA);
    }

    public String fecha(Object iso) {
        if (iso == null) {
            return "—";
        }
        String s = iso.toString();
        try {
            return s.length() == 10 ? LocalDate.parse(s).format(FECHA) : Instant.parse(s).atZone(ZONA).format(FECHA);
        } catch (Exception e) {
            return s;
        }
    }

    public String fechaHora(Object iso) {
        if (iso == null) {
            return "—";
        }
        try {
            return Instant.parse(iso.toString()).atZone(ZONA).format(FECHA_HORA);
        } catch (Exception e) {
            return iso.toString();
        }
    }

    public String mes(Object yyyyMM) {
        try {
            return java.time.YearMonth.parse(yyyyMM.toString()).atDay(1).format(MES);
        } catch (Exception e) {
            return String.valueOf(yyyyMM);
        }
    }

    /**
     * Hasta qué parada del recorrido Donante → Depósito → Camión → Entidad llegó una donación (1 a 4).
     * Vencida se quedó en el depósito; una entrega fallida, en el camión. Acepta también los estados de
     * las entregas de Logística (pendiente, planificada, no recibida...).
     */
    public int paradaRecorrido(Object estado) {
        return switch (String.valueOf(estado)) {
            case "EN_DEPOSITO", "ASIGNADA", "LISTA_PARA_ENTREGAR", "VENCIDA",
                 "PENDIENTE", "EN_PLANIFICACION", "PLANIFICADA", "CANCELADA" -> 2;
            case "EN_TRASLADO", "ENTREGA_FALLIDA", "NO_RECIBIDA" -> 3;
            case "ENTREGADA" -> 4;
            default -> 1;
        };
    }

    /** El recorrido se cortó: la donación no va a llegar a la entidad por este camino. */
    public boolean recorridoCortado(Object estado) {
        String e = String.valueOf(estado);
        return switch (e) {
            case "VENCIDA", "ENTREGA_FALLIDA", "NO_RECIBIDA", "CANCELADA" -> true;
            default -> false;
        };
    }

    public String claseEstado(Object estado) {
        return CLASE_ESTADO.getOrDefault(String.valueOf(estado), "neutro");
    }

    public String estado(Object estado) {
        return ETIQUETA_ESTADO.getOrDefault(String.valueOf(estado), String.valueOf(estado));
    }

    public String porcentaje(Object valor) {
        if (valor == null) {
            return "—";
        }
        double v = Double.parseDouble(valor.toString());
        return Math.round(v * 100) + "%";
    }

    /** "1 parada", "3 paradas": las cantidades nunca con plural fijo ("1 paradas") ni con "(s)". */
    public String cantidad(Object n, String singular, String plural) {
        long v = n instanceof Number num ? num.longValue() : 0;
        return v + " " + (v == 1 ? singular : plural);
    }

    private static final Map<String, String> ICONOS_CATEGORIA = Map.of(
            "alimentos", "alimentos", "vestimenta", "vestimenta", "mobiliario", "mobiliario",
            "abrigo y descanso", "abrigo", "útiles escolares", "utiles", "higiene", "higiene");

    /** Símbolo de /img/iconos.svg para una categoría; las que se agreguen al catálogo usan el genérico. */
    public String iconoCategoria(Object categoria) {
        return categoria == null ? "paquete"
                : ICONOS_CATEGORIA.getOrDefault(categoria.toString().trim().toLowerCase(Locale.ROOT), "paquete");
    }

    /** "2026-07" → "jul" (sin el punto de la abreviatura, que en un eje sobra). */
    public String mesCorto(Object yyyyMM) {
        try {
            String m = java.time.YearMonth.parse(yyyyMM.toString()).atDay(1)
                    .format(DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("es-AR")));
            return m.endsWith(".") ? m.substring(0, m.length() - 1) : m;
        } catch (Exception e) {
            return String.valueOf(yyyyMM);
        }
    }

    /**
     * Alto de una barra en % respecto de la mayor del gráfico. Un valor positivo nunca queda en 0 (se vería
     * como "no hay"), así que tiene un mínimo de 3%.
     */
    public int proporcion(Object valor, Collection<Map<String, Object>> conteos) {
        long v = valor instanceof Number n ? n.longValue() : 0;
        long maximo = conteos.stream().mapToLong(c -> c.get("cantidad") instanceof Number n ? n.longValue() : 0).max().orElse(0);
        if (v <= 0 || maximo <= 0) {
            return 0;
        }
        return (int) Math.max(3, Math.round(v * 100.0 / maximo));
    }

    public int max(Collection<Map<String, Object>> filas, String campo) {
        return filas.stream().mapToInt(f -> f.get(campo) == null ? 0 : ((Number) f.get(campo)).intValue()).max().orElse(0);
    }
}
