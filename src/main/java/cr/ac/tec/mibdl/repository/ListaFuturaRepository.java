package cr.ac.tec.mibdl.repository;

import cr.ac.tec.mibdl.data.ListaFutura;

import java.util.List;

/** Lista de lectura futura de cada usuario (tabla lista_lectura_futura). */
public interface ListaFuturaRepository {
    List<ListaFutura> findByUsuario(int usuarioId);

    void add(int usuarioId, int libroId, Integer prioridad);

    int delete(int usuarioId, int libroId);
}
