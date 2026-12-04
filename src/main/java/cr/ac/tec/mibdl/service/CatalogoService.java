package cr.ac.tec.mibdl.service;

import cr.ac.tec.mibdl.data.Autor;
import cr.ac.tec.mibdl.data.Formato;
import cr.ac.tec.mibdl.data.Genero;
import cr.ac.tec.mibdl.data.NuevaSaga;
import cr.ac.tec.mibdl.data.Saga;
import cr.ac.tec.mibdl.data.Tipo;
import cr.ac.tec.mibdl.repository.CatalogoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CatalogoService {

    private final CatalogoRepository catalogoRepository;

    public CatalogoService(CatalogoRepository catalogoRepository) {
        this.catalogoRepository = catalogoRepository;
    }

    public List<Tipo> listarTipos() {
        return catalogoRepository.findTipos();
    }

    public List<Genero> listarGeneros() {
        return catalogoRepository.findGeneros();
    }

    public List<Formato> listarFormatos() {
        return catalogoRepository.findFormatos();
    }

    public Formato crearFormato(Formato formato) {
        if (formato == null || vacio(formato.nombre())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del formato es obligatorio");
        }
        return catalogoRepository.saveFormato(formato.nombre().trim());
    }

    public List<Autor> listarAutores() {
        return catalogoRepository.findAutores();
    }

    public Autor crearAutor(Autor autor) {
        if (autor == null || vacio(autor.nombre())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre del autor es obligatorio");
        }
        return catalogoRepository.saveAutor(autor);
    }

    /** Cambia el nombre con el que publica el autor (su alias público). */
    public Autor cambiarAlias(int autorId, Autor datos) {
        if (datos == null || vacio(datos.nombre())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El alias es obligatorio");
        }
        catalogoRepository.findAutor(autorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Autor no encontrado"));
        return catalogoRepository.updateNombreAutor(autorId, datos.nombre().trim());
    }

    public List<Saga> listarSagas() {
        return catalogoRepository.findSagas();
    }

    @Transactional
    public Saga crearSaga(NuevaSaga saga) {
        if (saga == null || vacio(saga.nombre())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre de la saga es obligatorio");
        }
        return catalogoRepository.saveSaga(saga);
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
