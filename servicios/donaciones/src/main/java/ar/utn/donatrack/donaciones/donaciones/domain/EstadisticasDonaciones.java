package ar.utn.donatrack.donaciones.donaciones.domain;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Totales de un conjunto de donaciones para los gráficos de los paneles.
 *
 * @param porMes       los últimos N meses hasta el actual, en orden y con ceros (un mes sin donaciones también es dato)
 * @param porEstado    en el orden del circuito de la donación, sólo los estados con donaciones
 * @param porCategoria de mayor a menor
 */
public record EstadisticasDonaciones(long total, long bienes, List<Conteo> porMes, List<Conteo> porEstado,
                                     List<Conteo> porCategoria) {

    public static EstadisticasDonaciones de(List<ResumenDonacion> resumenes, YearMonth actual, ZoneId zona, int meses) {
        Map<YearMonth, Long> mensual = resumenes.stream().collect(Collectors.groupingBy(
                r -> YearMonth.from(r.registradaEn().atZone(zona)), Collectors.counting()));
        List<Conteo> porMes = new ArrayList<>();
        for (int i = meses - 1; i >= 0; i--) {
            YearMonth mes = actual.minusMonths(i);
            porMes.add(new Conteo(mes.toString(), mensual.getOrDefault(mes, 0L)));
        }

        Map<EstadoDonacion, Long> estados = resumenes.stream()
                .collect(Collectors.groupingBy(ResumenDonacion::estado, Collectors.counting()));
        List<Conteo> porEstado = Arrays.stream(EstadoDonacion.values()).filter(estados::containsKey)
                .map(e -> new Conteo(e.name(), estados.get(e))).toList();

        List<Conteo> porCategoria = resumenes.stream()
                .collect(Collectors.groupingBy(ResumenDonacion::categoria, Collectors.counting()))
                .entrySet().stream().map(e -> new Conteo(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(Conteo::cantidad).reversed().thenComparing(Conteo::clave))
                .toList();

        long bienes = resumenes.stream().mapToLong(ResumenDonacion::cantidad).sum();
        return new EstadisticasDonaciones(resumenes.size(), bienes, porMes, porEstado, porCategoria);
    }
}
