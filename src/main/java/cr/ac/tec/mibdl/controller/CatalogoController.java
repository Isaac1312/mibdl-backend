package cr.ac.tec.mibdl.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import cr.ac.tec.mibdl.data.Autor;
import cr.ac.tec.mibdl.data.Formato;
import cr.ac.tec.mibdl.data.Genero;
import cr.ac.tec.mibdl.data.NuevaSaga;
import cr.ac.tec.mibdl.data.Saga;
import cr.ac.tec.mibdl.data.Tipo;
import cr.ac.tec.mibdl.service.CatalogoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/tipos")
    public List<Tipo> tipos() {
        return catalogoService.listarTipos();
    }

    @GetMapping("/generos")
    public List<Genero> generos() {
        return catalogoService.listarGeneros();
    }

    @GetMapping("/formatos")
    public List<Formato> formatos() {
        return catalogoService.listarFormatos();
    }

    @PostMapping("/formatos")
    @ResponseStatus(HttpStatus.CREATED)
    public Formato crearFormato(@RequestBody Formato formato) {
        return catalogoService.crearFormato(formato);
    }

    @GetMapping("/autores")
    public List<Autor> autores() {
        return catalogoService.listarAutores();
    }

    @PostMapping("/autores")
    @ResponseStatus(HttpStatus.CREATED)
    public Autor crearAutor(@RequestBody Autor autor) {
        return catalogoService.crearAutor(autor);
    }

    @PatchMapping("/autores/{id}")
    public Autor cambiarAlias(@PathVariable("id") int id, @RequestBody Autor autor) {
        return catalogoService.cambiarAlias(id, autor);
    }

    @GetMapping("/sagas")
    public List<Saga> sagas() {
        return catalogoService.listarSagas();
    }

    @PostMapping("/sagas")
    @ResponseStatus(HttpStatus.CREATED)
    public Saga crearSaga(@RequestBody NuevaSaga saga) {
        return catalogoService.crearSaga(saga);
    }
}
