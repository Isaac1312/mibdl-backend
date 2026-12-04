package cr.ac.tec.mibdl.repository;

import cr.ac.tec.mibdl.data.NuevoUsuario;
import cr.ac.tec.mibdl.data.Usuario;

import java.util.Optional;

public interface UsuarioRepository {
    Optional<Usuario> findById(int id);

    Optional<Usuario> findByUserName(String nombreUsuario);

    Optional<Usuario> findByCredenciales(String nombreUsuario, String contrasena);

    Usuario save(NuevoUsuario usuario);
}
