package ar.utn.donatrack.donaciones.beneficiarias.application;

import ar.utn.donatrack.contratos.errores.RecursoNoEncontradoException;
import ar.utn.donatrack.contratos.errores.ReglaDeNegocioException;
import ar.utn.donatrack.donaciones.compartido.application.ServicioCuentas;
import ar.utn.donatrack.donaciones.beneficiarias.domain.EntidadBeneficiaria;
import ar.utn.donatrack.donaciones.beneficiarias.domain.EntidadRepositorio;
import ar.utn.donatrack.donaciones.beneficiarias.domain.NecesidadRepositorio;

import java.util.UUID;

/** Baja lógica de la entidad y de todas sus necesidades (dejan de participar del matchmaking). */
public class DarDeBajaEntidad {

    private final EntidadRepositorio entidades;
    private final NecesidadRepositorio necesidades;
    private final ServicioCuentas cuentas;
    private final EntregasEnCurso entregasEnCurso;

    public DarDeBajaEntidad(EntidadRepositorio entidades, NecesidadRepositorio necesidades, ServicioCuentas cuentas,
                            EntregasEnCurso entregasEnCurso) {
        this.entidades = entidades;
        this.necesidades = necesidades;
        this.cuentas = cuentas;
        this.entregasEnCurso = entregasEnCurso;
    }

    public void ejecutar(UUID id) {
        EntidadBeneficiaria e = entidades.buscar(id).orElseThrow(() -> new RecursoNoEncontradoException("Entidad", id));
        // Antes la baja procedía y esas entregas seguían entrando en la planificación de rutas. Decisión del
        // equipo: rechazarla, para que nadie pierda de vista una donación sin enterarse.
        long pendientes = entregasEnCurso.deEntidad(id);
        if (pendientes > 0) {
            throw new ReglaDeNegocioException("La entidad tiene " + pendientes
                    + (pendientes == 1 ? " entrega en curso" : " entregas en curso")
                    + ": reasigná esas donaciones o devolvelas al depósito antes de darla de baja");
        }
        e.darDeBaja();
        entidades.guardar(e);
        necesidades.deEntidad(id).forEach(n -> {
            n.darDeBaja();
            necesidades.guardar(n);
        });
        cuentas.darDeBaja(id.toString()); // todas sus cuentas (una entidad puede tener varios emails)
    }
}
