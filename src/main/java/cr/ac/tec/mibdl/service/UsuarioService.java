package cr.ac.tec.mibdl.service;

import cr.ac.tec.mibdl.data.Credenciales;
import cr.ac.tec.mibdl.data.NuevoUsuario;
import cr.ac.tec.mibdl.data.Usuario;
import cr.ac.tec.mibdl.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /** Login: busca solo al usuario digitado. Lanza 404 si no existe. */
    public Usuario buscarPorUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        return usuarioRepository.findByUserName(username.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    /** Login: el usuario y la contraseña tienen que coincidir. Lanza 401 si no. */
    public Usuario login(Credenciales c) {
        if (c == null || vacio(c.nombreUsuario()) || vacio(c.contrasena())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe indicar nombreUsuario y contrasena");
        }
        return usuarioRepository.findByCredenciales(c.nombreUsuario().trim(), c.contrasena())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));
    }

    public Usuario obtener(int id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario crear(NuevoUsuario u) {
        if (vacio(u.nombreUsuario()) || vacio(u.nombre()) || vacio(u.apellidos())
                || vacio(u.correo()) || vacio(u.contrasena())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Todos los campos son obligatorios: nombreUsuario, nombre, apellidos, correo y contrasena");
        }
        return usuarioRepository.save(new NuevoUsuario(u.nombreUsuario().trim(), u.nombre().trim(),
                u.apellidos().trim(), u.correo().trim(), u.contrasena()));
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
