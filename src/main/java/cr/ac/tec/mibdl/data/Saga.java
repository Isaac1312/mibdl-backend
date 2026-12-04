package cr.ac.tec.mibdl.data;

import java.util.List;

/** Saga con los nombres de sus géneros (tabla saga_genero). */
public record Saga(Integer id, String nombre, String descripcion, List<String> generos) {
}
