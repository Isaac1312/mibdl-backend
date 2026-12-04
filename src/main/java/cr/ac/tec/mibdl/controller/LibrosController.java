package cr.ac.tec.mibdl.controller;

import cr.ac.tec.mibdl.data.Libro;
import cr.ac.tec.mibdl.data.NuevaVersion;
import cr.ac.tec.mibdl.data.NuevoLibro;
import cr.ac.tec.mibdl.data.Version;
import cr.ac.tec.mibdl.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/libros")
public class LibrosController {

    private final LibroService libroService;

    public LibrosController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping
    public List<Libro> listar() {
        return libroService.listar();
    }

    @GetMapping("/{id}")
    public Libro obtener(@PathVariable("id") int id) {
        return libroService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Libro crear(@RequestBody NuevoLibro libro) {
        return libroService.crear(libro);
    }

    @GetMapping("/{id}/versiones")
    public List<Version> versiones(@PathVariable("id") int id) {
        return libroService.listarVersiones(id);
    }

    @PostMapping("/{id}/versiones")
    @ResponseStatus(HttpStatus.CREATED)
    public Version crearVersion(@PathVariable("id") int id, @RequestBody NuevaVersion version) {
        return libroService.crearVersion(id, version);
    }
}
