package cr.ac.tec.mibdl.service;

import cr.ac.tec.mibdl.data.Libro;
import cr.ac.tec.mibdl.data.NuevaVersion;
import cr.ac.tec.mibdl.data.NuevoLibro;
import cr.ac.tec.mibdl.data.Version;
import cr.ac.tec.mibdl.repository.LibroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public Libro obtener(int id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
    }

    /** Crea el libro, sus autores, sus géneros y (si viene totalPaginas) su primera edición. */
    @Transactional
    public Libro crear(NuevoLibro n) {
        if (n.titulo() == null || n.titulo().trim().isEmpty() || n.tipoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El título y el tipo son obligatorios");
        }
        int libroId = libroRepository.insert(new NuevoLibro(n.titulo().trim(), n.fechaPublicacion(),
                n.totalCapitulos(), n.tipoId(), n.sagaId(), n.volumen(), null, null, null, null, null));
        if (n.autorIds() != null) {
            for (Integer autorId : n.autorIds()) {
                libroRepository.addAutor(libroId, autorId);
            }
        }
        if (n.generoIds() != null) {
            for (Integer generoId : n.generoIds()) {
                libroRepository.addGenero(libroId, generoId);
            }
        }
        if (n.totalPaginas() != null) {
            libroRepository.saveVersion(libroId, new NuevaVersion(n.editorial(), n.fechaEdicion(), n.totalPaginas()));
        }
        return obtener(libroId);
    }

    public List<Version> listarVersiones(int libroId) {
        obtener(libroId);
        return libroRepository.findVersiones(libroId);
    }

    public Version crearVersion(int libroId, NuevaVersion v) {
        obtener(libroId);
        if (v == null || v.totalPaginas() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El total de páginas es obligatorio");
        }
        return libroRepository.saveVersion(libroId, v);
    }
}
