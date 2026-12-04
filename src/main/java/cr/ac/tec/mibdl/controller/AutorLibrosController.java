package cr.ac.tec.mibdl.controller;

import cr.ac.tec.mibdl.data.LibroPublicado;
import cr.ac.tec.mibdl.data.RetiroLibro;
import cr.ac.tec.mibdl.service.LibroService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Libros publicados por un autor. */
@RestController
@RequestMapping("/api/v1/autores/{autorId}/libros")
public class AutorLibrosController {

    private final LibroService libroService;

    public AutorLibrosController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping
    public List<LibroPublicado> listar(@PathVariable("autorId") int autorId) {
        return libroService.listarPublicados(autorId);
    }

    @DeleteMapping("/{libroId}")
    public RetiroLibro quitar(@PathVariable("autorId") int autorId, @PathVariable("libroId") int libroId) {
        return libroService.quitar(autorId, libroId);
    }
}
