package cr.ac.tec.mibdl.repository;

import java.util.List;
import java.util.Optional;

import cr.ac.tec.mibdl.data.ListaLectura;

public interface ListaLecturaRepo {

    List<ListaLectura> findByUsuarioId(Integer usuarioId);

    Optional<ListaLectura> findOne(Integer usuarioId, Integer libroId);

    void insert(ListaLectura item);

    int delete(Integer usuarioId, Integer libroId);
}
