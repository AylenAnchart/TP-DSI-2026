package ar.utn.donatrack.front.web;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * CSV pensado para abrirse con Excel en castellano: separador ';' (la coma es el separador decimal), BOM para que
 * reconozca UTF-8 y fin de línea CRLF (RFC 4180). Los textos que empiezan con = + - @ se anteponen con un apóstrofo
 * para que Excel no los ejecute como fórmula (inyección de fórmulas, OWASP "CSV Injection").
 */
public final class TablaCsv {

    private static final char SEPARADOR = ';';
    private final StringBuilder contenido = new StringBuilder("﻿");

    public TablaCsv(List<String> encabezados) {
        agregar(List.copyOf(encabezados));
    }

    public TablaCsv fila(List<?> valores) {
        agregar(valores);
        return this;
    }

    public byte[] bytes() {
        return contenido.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void agregar(List<?> valores) {
        for (int i = 0; i < valores.size(); i++) {
            if (i > 0) {
                contenido.append(SEPARADOR);
            }
            contenido.append(celda(valores.get(i)));
        }
        contenido.append("\r\n");
    }

    private static String celda(Object valor) {
        if (valor == null) {
            return "";
        }
        if (valor instanceof Number) {
            return valor.toString();
        }
        String texto = valor.toString();
        if (!texto.isEmpty() && "=+-@\t\r".indexOf(texto.charAt(0)) >= 0) {
            texto = "'" + texto;
        }
        if (texto.indexOf(SEPARADOR) >= 0 || texto.indexOf('"') >= 0 || texto.indexOf('\n') >= 0 || texto.indexOf('\r') >= 0) {
            return '"' + texto.replace("\"", "\"\"") + '"';
        }
        return texto;
    }
}
