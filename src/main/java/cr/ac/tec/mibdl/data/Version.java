package cr.ac.tec.mibdl.data;

import java.time.LocalDate;

/** Edición de un libro (tabla version). */
public record Version(Integer id, Integer libroId, String editorial, LocalDate fechaEdicion,
                      Integer totalPaginas) {
}
