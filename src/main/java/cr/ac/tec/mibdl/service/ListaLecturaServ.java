package cr.ac.tec.mibdl.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import cr.ac.tec.mibdl.data.ListaLectura;
import cr.ac.tec.mibdl.repository.ListaLecturaRepo;

@Service
public class ListaLecturaServ {

    private final ListaLecturaRepo listaLecturaRepo;

    public ListaLecturaServ(ListaLecturaRepo listaLecturaRepo) {
        this.listaLecturaRepo = listaLecturaRepo;
    }

    public List<ListaLectura> getListaDeUsuario(Integer usuarioId) {
        return listaLecturaRepo.findByUsuarioId(usuarioId);
    }

    public ListaLectura agregarLibro(Integer usuarioId, ListaLectura nuevo) {
        //libro se agrega
        if (nuevo == null || nuevo.getLibroId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar libroId");
        }
        //la prioridad es opcional pero debe estar entre 1 y 5
        Integer prioridad = nuevo.getPrioridad();
        if (prioridad != null && (prioridad < 1 || prioridad > 5)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La prioridad debe estar entre 1 y 5");
        }

        nuevo.setUsuarioId(usuarioId); //el usuario sale de la URL
        try {
            listaLecturaRepo.insert(nuevo);
        } catch (DuplicateKeyException e) {
            //el libro ya estaba en la lista
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El libro ya está en la lista por leer");
        } catch (DataIntegrityViolationException e) {
            //no existe ese usuario o ese libro
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el usuario o el libro indicado");
        }

        return listaLecturaRepo.findOne(usuarioId, nuevo.getLibroId()).orElseThrow();
    }

    public void quitarLibro(Integer usuarioId, Integer libroId) {
        int borrados = listaLecturaRepo.delete(usuarioId, libroId);
        if (borrados == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ese libro no está en la lista por leer");
        }
    }
}
