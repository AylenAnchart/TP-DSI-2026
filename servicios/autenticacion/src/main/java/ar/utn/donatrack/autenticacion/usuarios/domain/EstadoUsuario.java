package ar.utn.donatrack.autenticacion.usuarios.domain;

public enum EstadoUsuario {
    /*
     * OJO al agregar valores: Hibernate crea la columna con un CHECK de los valores existentes y ddl-auto=update
     * NO lo actualiza, así que un valor nuevo es rechazado por las bases ya creadas (pasó con DADA_DE_BAJA).
     * Una baja usa BLOQUEADO: ya impide ingresar y no requiere migrar ninguna base.
     */
    PENDIENTE_ACTIVACION, ACTIVO, BLOQUEADO
}
