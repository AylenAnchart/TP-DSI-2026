package ar.utn.donatrack.donaciones.donaciones.application;

import ar.utn.donatrack.donaciones.compartido.application.Solicitante;
import ar.utn.donatrack.donaciones.donaciones.domain.DonacionRepositorio;
import ar.utn.donatrack.donaciones.donaciones.domain.EstadisticasDonaciones;
import ar.utn.donatrack.donaciones.donaciones.domain.FiltroDonaciones;

import java.time.Clock;
import java.time.YearMonth;

/** Estadísticas para los paneles: cada actor ve las de lo suyo (misma regla que el listado). */
public class ConsultarEstadisticas {

    private static final int MESES = 6;
    private final DonacionRepositorio donaciones;
    private final Clock reloj;

    public ConsultarEstadisticas(DonacionRepositorio donaciones, Clock reloj) {
        this.donaciones = donaciones;
        this.reloj = reloj;
    }

    public EstadisticasDonaciones ejecutar(Solicitante s) {
        FiltroDonaciones filtro = ConsultasDonaciones.acotado(FiltroDonaciones.ninguno(), s);
        return EstadisticasDonaciones.de(donaciones.resumir(filtro), YearMonth.now(reloj), reloj.getZone(), MESES);
    }
}
