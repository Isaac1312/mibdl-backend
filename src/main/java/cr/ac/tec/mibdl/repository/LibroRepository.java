package cr.ac.tec.mibdl.repository;

import cr.ac.tec.mibdl.data.LibroPublicado;
import cr.ac.tec.mibdl.data.Libro;
import cr.ac.tec.mibdl.data.NuevaVersion;
import cr.ac.tec.mibdl.data.NuevoLibro;
import cr.ac.tec.mibdl.data.Version;

import java.util.List;
import java.util.Optional;

/** Libros y sus ediciones (tablas libro, version, libro_autor, libro_genero). */
public interface LibroRepository {
    List<Libro> findAll();

    Optional<Libro> findById(int id);

    /** Inserta solo la fila de libro y devuelve su id. */
    int insert(NuevoLibro libro);

    void addAutor(int libroId, int autorId);

    void addGenero(int libroId, int generoId);

    List<Version> findVersiones(int libroId);

    Version saveVersion(int libroId, NuevaVersion version);

    List<LibroPublicado> findPublicados(int autorId);

    boolean esDelAutor(int libroId, int autorId);

    /** Cuántas personas distintas tienen progreso sobre alguna edición del libro. */
    int contarLectores(int libroId);

    void delete(int libroId);

    /** Lo saca del catálogo sin borrarlo: quita sus autores, géneros y su lugar en las listas por leer. */
    void retirar(int libroId);
}
