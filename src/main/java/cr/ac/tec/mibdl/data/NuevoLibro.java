package cr.ac.tec.mibdl.data;

import java.time.LocalDate;
import java.util.List;

/**
 * Datos para crear un libro. Si viene totalPaginas se crea también su primera versión (edición).
 */
public record NuevoLibro(String titulo, LocalDate fechaPublicacion, Integer totalCapitulos,
                         Integer tipoId, Integer sagaId, Integer volumen,
                         List<Integer> autorIds, List<Integer> generoIds,
                         String editorial, LocalDate fechaEdicion, Integer totalPaginas) {
}
