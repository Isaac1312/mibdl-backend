package cr.ac.tec.mibdl.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cr.ac.tec.mibdl.data.ListaLectura;
import cr.ac.tec.mibdl.service.ListaLecturaServ;

@RestController
@RequestMapping("/api/v1/usuarios/{usuarioId}/lista-por-leer")
public class ListaLecturaController {

    private final ListaLecturaServ listaLecturaServ;

    public ListaLecturaController(ListaLecturaServ listaLecturaServ) {
        this.listaLecturaServ = listaLecturaServ;
    }

    @GetMapping
    public List<ListaLectura> getLista(@PathVariable Integer usuarioId) {
        return listaLecturaServ.getListaDeUsuario(usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListaLectura agregarLibro(@PathVariable Integer usuarioId,
                                     @RequestBody ListaLectura nuevo) {
        return listaLecturaServ.agregarLibro(usuarioId, nuevo);
    }

    @DeleteMapping("/{libroId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarLibro(@PathVariable Integer usuarioId,
                            @PathVariable Integer libroId) {
        listaLecturaServ.quitarLibro(usuarioId, libroId);
    }
}
