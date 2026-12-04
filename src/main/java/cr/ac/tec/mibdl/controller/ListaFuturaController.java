package cr.ac.tec.mibdl.controller;

import cr.ac.tec.mibdl.data.ListaFutura;
import cr.ac.tec.mibdl.data.NuevaListaFutura;
import cr.ac.tec.mibdl.service.ListaFuturaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios/{usuarioId}/lista-futura")
public class ListaFuturaController {

    private final ListaFuturaService listaFuturaService;

    public ListaFuturaController(ListaFuturaService listaFuturaService) {
        this.listaFuturaService = listaFuturaService;
    }

    @GetMapping
    public List<ListaFutura> listar(@PathVariable("usuarioId") int usuarioId) {
        return listaFuturaService.listar(usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<ListaFutura> agregar(@PathVariable("usuarioId") int usuarioId,
                                     @RequestBody NuevaListaFutura item) {
        return listaFuturaService.agregar(usuarioId, item);
    }

    @DeleteMapping("/{libroId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitar(@PathVariable("usuarioId") int usuarioId, @PathVariable("libroId") int libroId) {
        listaFuturaService.quitar(usuarioId, libroId);
    }
}
