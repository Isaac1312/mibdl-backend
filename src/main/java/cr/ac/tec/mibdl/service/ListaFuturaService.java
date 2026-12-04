package cr.ac.tec.mibdl.service;

import cr.ac.tec.mibdl.data.ListaFutura;
import cr.ac.tec.mibdl.data.NuevaListaFutura;
import cr.ac.tec.mibdl.repository.ListaFuturaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ListaFuturaService {

    private final ListaFuturaRepository listaFuturaRepository;
    private final UsuarioService usuarioService;

    public ListaFuturaService(ListaFuturaRepository listaFuturaRepository, UsuarioService usuarioService) {
        this.listaFuturaRepository = listaFuturaRepository;
        this.usuarioService = usuarioService;
    }

    public List<ListaFutura> listar(int usuarioId) {
        usuarioService.obtener(usuarioId);
        return listaFuturaRepository.findByUsuario(usuarioId);
    }

    public List<ListaFutura> agregar(int usuarioId, NuevaListaFutura n) {
        usuarioService.obtener(usuarioId);
        if (n.libroId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "libroId es obligatorio");
        }
        listaFuturaRepository.add(usuarioId, n.libroId(), n.prioridad());
        return listaFuturaRepository.findByUsuario(usuarioId);
    }

    public void quitar(int usuarioId, int libroId) {
        if (listaFuturaRepository.delete(usuarioId, libroId) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El libro no está en la lista");
        }
    }
}
