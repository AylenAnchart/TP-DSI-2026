package ar.utn.donatrack.donaciones.donantes.application;

import ar.utn.donatrack.contratos.errores.RecursoNoEncontradoException;
import ar.utn.donatrack.donaciones.compartido.application.ServicioCuentas;
import ar.utn.donatrack.donaciones.donantes.domain.Donante;
import ar.utn.donatrack.donaciones.donantes.domain.DonanteRepositorio;

import java.util.UUID;

/** Baja lógica: el historial de donaciones debe seguir siendo trazable. */
public class DarDeBajaDonante {

    private final DonanteRepositorio donantes;
    private final ServicioCuentas cuentas;

    public DarDeBajaDonante(DonanteRepositorio donantes, ServicioCuentas cuentas) {
        this.donantes = donantes;
        this.cuentas = cuentas;
    }

    public void ejecutar(UUID donanteId) {
        Donante d = donantes.buscar(donanteId).orElseThrow(() -> new RecursoNoEncontradoException("Donante", donanteId));
        d.darDeBaja();
        donantes.guardar(d); // flush: un error local aparece antes de tocar Autenticación
        // Sin esto la persona dada de baja seguía pudiendo ingresar. Si Autenticación falla, la baja se revierte.
        cuentas.darDeBaja(donanteId.toString());
    }
}
