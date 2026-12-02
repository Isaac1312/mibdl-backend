package cr.ac.tec.mibdl.repository;

import java.util.List;
import java.util.Optional;

import cr.ac.tec.mibdl.data.Formato;

public interface FormatoRepo {

    List<Formato> findAll();

    Optional<Formato> findById(Integer id);
}