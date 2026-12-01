package ar.utn.donatrack.incentivos.misiones.application;

import ar.utn.donatrack.contratos.eventos.EventosDonaciones;
import ar.utn.donatrack.incentivos.misiones.domain.Repositorios;

/**
 * Integración Donaciones → Incentivos: mantiene al día la proyección del perfil (nombre para el ranking,
 * contacto para los avisos de misión cumplida). Si el donante todavía no donó no hay perfil: se crea con su
 * primera donación, ya con los datos vigentes.
 */
public class ProcesarDonanteActualizado {

    private final Repositorios.PerfilRepositorio perfiles;

    public ProcesarDonanteActualizado(Repositorios.PerfilRepositorio perfiles) {
        this.perfiles = perfiles;
    }

    public void ejecutar(EventosDonaciones.DonanteActualizado e) {
        EventosDonaciones.DonanteResumen d = e.donante();
        perfiles.buscar(d.id()).ifPresent(perfil -> {
            perfil.actualizarContacto(d.nombre(), d.email(), d.telefono(), d.whatsapp(), d.medioPreferido());
            perfiles.guardar(perfil);
        });
    }
}
