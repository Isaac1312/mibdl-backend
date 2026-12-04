package cr.ac.tec.mibdl.repository;

import cr.ac.tec.mibdl.data.NuevoUsuario;
import cr.ac.tec.mibdl.data.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcUsuarioRepository implements UsuarioRepository {

    private static final String SELECT =
            "SELECT usuarioid, nombre_usuario, nombre, apellidos, correo, fecha_registro FROM usuario ";

    private static final RowMapper<Usuario> MAPPER = (rs, n) -> new Usuario(
            rs.getInt("usuarioid"),
            rs.getString("nombre_usuario"),
            rs.getString("nombre"),
            rs.getString("apellidos"),
            rs.getString("correo"),
            Filas.fecha(rs, "fecha_registro"));

    private final JdbcTemplate jdbc;

    public JdbcUsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Usuario> findById(int id) {
        List<Usuario> filas = jdbc.query(SELECT + "WHERE usuarioid = ?", MAPPER, id);
        return filas.stream().findFirst();
    }

    @Override
    public Optional<Usuario> findByUserName(String nombreUsuario) {
        List<Usuario> filas = jdbc.query(SELECT + "WHERE lower(nombre_usuario) = lower(?)", MAPPER, nombreUsuario);
        return filas.stream().findFirst();
    }

    @Override
    public Optional<Usuario> findByCredenciales(String nombreUsuario, String contrasena) {
        List<Usuario> filas = jdbc.query(SELECT + "WHERE lower(nombre_usuario) = lower(?) AND contrasena = ?",
                MAPPER, nombreUsuario, contrasena);
        return filas.stream().findFirst();
    }

    @Override
    public Usuario save(NuevoUsuario u) {
        Integer id = jdbc.queryForObject(
                "INSERT INTO usuario (nombre_usuario, nombre, apellidos, correo, contrasena) "
                        + "VALUES (?, ?, ?, ?, ?) RETURNING usuarioid",
                Integer.class, u.nombreUsuario(), u.nombre(), u.apellidos(), u.correo(), u.contrasena());
        return findById(id).orElseThrow();
    }
}
