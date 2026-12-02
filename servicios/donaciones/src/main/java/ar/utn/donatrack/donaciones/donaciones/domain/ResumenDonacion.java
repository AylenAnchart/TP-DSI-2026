package ar.utn.donatrack.donaciones.donaciones.domain;

import java.time.Instant;

/** Lo mínimo de una donación para las estadísticas: se lee sin cargar bienes ni historial. */
public record ResumenDonacion(EstadoDonacion estado, String categoria, Instant registradaEn, int cantidad) {
}
