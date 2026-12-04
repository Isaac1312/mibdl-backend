package cr.ac.tec.mibdl.data;

import java.time.LocalDate;
import java.util.List;

/**
 * Libro con sus datos relacionados. La lista de géneros une los géneros propios del libro
 * (libro_genero) con los de su saga (saga_genero).
 */
public record Libro(Integer id, String titulo, LocalDate fechaPublicacion, Integer totalCapitulos,
                    Integer tipoId, String tipo, Integer sagaId, String saga, Integer volumen,
                    List<String> autores, List<String> generos) {
}
