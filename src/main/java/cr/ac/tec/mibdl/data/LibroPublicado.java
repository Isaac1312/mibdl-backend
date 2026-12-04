package cr.ac.tec.mibdl.data;

import java.time.LocalDate;
import java.util.List;

/** Libro de un autor, con su primera edición y cuántas personas lo han empezado a leer. */
public record LibroPublicado(Integer id, String titulo, LocalDate fechaPublicacion, Integer totalCapitulos,
                             String tipo, String saga, Integer volumen, List<String> generos,
                             String editorial, Integer totalPaginas, Integer lectores) {
}
