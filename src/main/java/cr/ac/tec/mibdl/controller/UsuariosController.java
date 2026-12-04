package cr.ac.tec.mibdl.controller;

import cr.ac.tec.mibdl.data.Credenciales;
import cr.ac.tec.mibdl.data.NuevoUsuario;
import cr.ac.tec.mibdl.data.Usuario;
import cr.ac.tec.mibdl.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuariosController {

    private final UsuarioService usuarioService;

    public UsuariosController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/byusername/{username}")
    public Usuario getByUsername(@PathVariable("username") String username) {
        return usuarioService.buscarPorUsername(username);
    }

    @PostMapping("/login")
    public Usuario login(@RequestBody Credenciales credenciales) {
        return usuarioService.login(credenciales);
    }

    @GetMapping("/{id}")
    public Usuario getById(@PathVariable("id") int id) {
        return usuarioService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@RequestBody NuevoUsuario usuario) {
        return usuarioService.crear(usuario);
    }


    @GetMapping("/test")
    public String test() {
        return "ok";
    }
}
