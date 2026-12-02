package ar.utn.donatrack.donaciones.donaciones.domain;

import ar.utn.donatrack.donaciones.compartido.domain.Cantidades;
import ar.utn.donatrack.donaciones.compartido.domain.Textos;

/** Bien físico dentro de una donación (ya segmentada). */
public record Bien(String descripcion, int cantidad, String fotoUrl) {
    public Bien {
        descripcion = Textos.requerido(descripcion, "descripción del bien");
        Cantidades.validar(cantidad, "La cantidad de '" + descripcion + "'");
    }
}
