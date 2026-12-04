package cr.ac.tec.mibdl.data;

/** Se usa tanto para devolver autores como para crearlos (el id viene vacío al crear). */
public record Autor(Integer id, String nombre, String apellidos, String alias) {
}
