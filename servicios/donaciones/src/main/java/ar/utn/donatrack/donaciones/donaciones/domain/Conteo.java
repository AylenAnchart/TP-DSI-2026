package ar.utn.donatrack.donaciones.donaciones.domain;

/** Una barra de un gráfico: qué se cuenta ({@code clave}) y cuántas donaciones hay. */
public record Conteo(String clave, long cantidad) {
}
