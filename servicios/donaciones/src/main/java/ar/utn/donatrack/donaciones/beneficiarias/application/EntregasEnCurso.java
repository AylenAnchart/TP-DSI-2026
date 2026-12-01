package ar.utn.donatrack.donaciones.beneficiarias.application;

import java.util.UUID;

/**
 * Puerto: cuántas donaciones están asignadas a una entidad y todavía no se le entregaron (asignadas, listas,
 * en traslado o con entrega fallida). Lo implementa el módulo de donaciones, que ya depende de este: declararlo
 * acá evita el ciclo beneficiarias → donaciones.
 */
@FunctionalInterface
public interface EntregasEnCurso {

    long deEntidad(UUID entidadId);
}
