package ar.utn.donatrack.front.web;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exportación de reportes: el CSV se abre con Excel en una PC configurada en castellano, que usa ';' como
 * separador (la coma es el separador decimal) y necesita el BOM para leer los acentos en UTF-8.
 */
class TablaCsvTest {

    private static String texto(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }

    @Test
    void empiezaConBomYUsaPuntoYComaYFinDeLineaCrlf() {
        byte[] csv = new TablaCsv(List.of("Donación", "Cantidad"))
                .fila(List.of("Frazadas", 20))
                .bytes();

        assertThat(Arrays.copyOf(csv, 3)).containsExactly(0xEF, 0xBB, 0xBF);
        assertThat(texto(csv)).isEqualTo("﻿Donación;Cantidad\r\nFrazadas;20\r\n");
    }

    @Test
    void escapaSeparadoresComillasYSaltosDeLinea() {
        String csv = texto(new TablaCsv(List.of("Texto"))
                .fila(List.of("Sillas; mesas"))
                .fila(List.of("Dijo \"gracias\""))
                .fila(List.of("dos\nrenglones"))
                .bytes());

        assertThat(csv).contains("\"Sillas; mesas\"\r\n", "\"Dijo \"\"gracias\"\"\"\r\n", "\"dos\nrenglones\"\r\n");
    }

    @Test
    void neutralizaFormulasParaQueExcelNoLasEjecute() {
        // Inyección de fórmulas (CSV injection): un donante llamado "=HYPERLINK(...)" no debe ejecutarse al abrir.
        String csv = texto(new TablaCsv(List.of("Nombre"))
                .fila(List.of("=HYPERLINK(\"http://x\")"))
                .fila(List.of("+54 11 5555"))
                .fila(List.of("@SUM(A1)"))
                .fila(List.of("-2"))
                .bytes());

        assertThat(csv).contains("\"'=HYPERLINK(\"\"http://x\"\")\"", "'+54 11 5555", "'@SUM(A1)", "'-2");
    }

    @Test
    void unValorNuloQuedaVacio() {
        String csv = texto(new TablaCsv(List.of("A", "B")).fila(Arrays.asList(null, "x")).bytes());

        assertThat(csv).endsWith(";x\r\n");
    }
}
