package ar.utn.donatrack.donaciones.compartido.domain;

import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;

/**
 * Tope de unidades para una necesidad o un bien. Sin él se aceptaban 2.000.000.000 unidades, y al sumar lo
 * comprometido o lo recibido el int se desbordaba a negativo. Un millón cubre de sobra cualquier pedido real.
 */
public final class Cantidades {

    public static final int MAXIMA = 1_000_000;

    private Cantidades() {
    }

    /** @param que lo que se está contando, para el mensaje ("La cantidad requerida", "La cantidad de 'Fideos'") */
    public static int validar(int cantidad, String que) {
        if (cantidad <= 0) {
            throw new ReglaDeNegocioException(que + " debe ser mayor a cero");
        }
        if (cantidad > MAXIMA) {
            throw new ReglaDeNegocioException(que + " no puede superar 1.000.000 unidades");
        }
        return cantidad;
    }
}
