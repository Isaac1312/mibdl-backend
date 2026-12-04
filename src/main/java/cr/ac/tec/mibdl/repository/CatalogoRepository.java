package cr.ac.tec.mibdl.repository;

import java.util.Optional;
import cr.ac.tec.mibdl.data.Autor;
import cr.ac.tec.mibdl.data.Formato;
import cr.ac.tec.mibdl.data.Genero;
import cr.ac.tec.mibdl.data.NuevaSaga;
import cr.ac.tec.mibdl.data.Saga;
import cr.ac.tec.mibdl.data.Tipo;

import java.util.List;

/** Tablas de catálogo: tipo, genero, formato, autor, saga (y saga_genero). */
public interface CatalogoRepository {
    List<Tipo> findTipos();

    List<Genero> findGeneros();

    List<Formato> findFormatos();

    Formato saveFormato(String nombre);

    List<Autor> findAutores();

    Autor saveAutor(Autor autor);

    Optional<Autor> findAutor(int id);

    Autor updateNombreAutor(int id, String nombre);

    List<Saga> findSagas();

    Saga saveSaga(NuevaSaga saga);
}
