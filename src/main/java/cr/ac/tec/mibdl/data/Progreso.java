package cr.ac.tec.mibdl.data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Una fila de la vista vw_progreso_lectura. */
public record Progreso(Integer id, Integer usuarioId, String titulo, String tipo, String saga,
                       Integer volumen, String editorial, Integer totalPaginas, String formato,
                       String estado, LocalDate fechaInicio, LocalDate fechaFin,
                       Integer calificacion, Integer paginasLeidas, Integer minutosTotales,
                       BigDecimal porcentajeLeido) {
}
