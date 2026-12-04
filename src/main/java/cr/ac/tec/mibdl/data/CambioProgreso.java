package cr.ac.tec.mibdl.data;

import java.time.LocalDate;

/** Campos que se pueden cambiar de un progreso; los que vienen vacíos no se tocan. */
public record CambioProgreso(String estado, Integer calificacion, LocalDate fechaFin) {
}
