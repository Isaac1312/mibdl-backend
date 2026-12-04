package cr.ac.tec.mibdl.repository;

import java.util.Optional;
import cr.ac.tec.mibdl.data.Autor;
import cr.ac.tec.mibdl.data.Formato;
import cr.ac.tec.mibdl.data.Genero;
import cr.ac.tec.mibdl.data.NuevaSaga;
import cr.ac.tec.mibdl.data.Saga;
import cr.ac.tec.mibdl.data.Tipo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcCatalogoRepository implements CatalogoRepository {

    private static final String SELECT_SAGA = """
            SELECT s.sagaid, s.nombre, s.descripcion,
                   ARRAY(SELECT g.nombre
                         FROM saga_genero sg JOIN genero g ON g.generoid = sg.generoid
                         WHERE sg.sagaid = s.sagaid
                         ORDER BY g.nombre) AS generos
            FROM saga s
            """;

    private static final RowMapper<Saga> SAGA_MAPPER = (rs, n) -> new Saga(
            rs.getInt("sagaid"), rs.getString("nombre"), rs.getString("descripcion"),
            Filas.textos(rs, "generos"));

    private static final RowMapper<Autor> AUTOR_MAPPER = (rs, n) -> new Autor(
            rs.getInt("autorid"), rs.getString("nombre"), rs.getString("apellidos"), rs.getString("alias"));

    private final JdbcTemplate jdbc;

    public JdbcCatalogoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Tipo> findTipos() {
        return jdbc.query("SELECT tipoid, nombre FROM tipo ORDER BY nombre",
                (rs, n) -> new Tipo(rs.getInt("tipoid"), rs.getString("nombre")));
    }

    @Override
    public List<Genero> findGeneros() {
        return jdbc.query("SELECT generoid, nombre FROM genero ORDER BY nombre",
                (rs, n) -> new Genero(rs.getInt("generoid"), rs.getString("nombre")));
    }

    @Override
    public List<Formato> findFormatos() {
        return jdbc.query("SELECT formatoid, nombre FROM formato ORDER BY nombre",
                (rs, n) -> new Formato(rs.getInt("formatoid"), rs.getString("nombre")));
    }

    @Override
    public Formato saveFormato(String nombre) {
        Integer id = jdbc.queryForObject(
                "INSERT INTO formato (nombre) VALUES (?) RETURNING formatoid", Integer.class, nombre);
        return new Formato(id, nombre);
    }

    @Override
    public List<Autor> findAutores() {
        return jdbc.query("SELECT autorid, nombre, apellidos, alias FROM autor ORDER BY nombre, apellidos",
                AUTOR_MAPPER);
    }

    @Override
    public Autor saveAutor(Autor a) {
        Integer id = jdbc.queryForObject(
                "INSERT INTO autor (nombre, apellidos, alias) VALUES (?, ?, ?) RETURNING autorid",
                Integer.class, a.nombre(), a.apellidos(), a.alias());
        return new Autor(id, a.nombre(), a.apellidos(), a.alias());
    }

    @Override
    public List<Saga> findSagas() {
        return jdbc.query(SELECT_SAGA + "ORDER BY s.nombre", SAGA_MAPPER);
    }

    @Override
    public Saga saveSaga(NuevaSaga s) {
        Integer id = jdbc.queryForObject(
                "INSERT INTO saga (nombre, descripcion) VALUES (?, ?) RETURNING sagaid",
                Integer.class, s.nombre(), s.descripcion());
        if (s.generoIds() != null) {
            for (Integer generoId : s.generoIds()) {
                jdbc.update("INSERT INTO saga_genero (sagaid, generoid) VALUES (?, ?)", id, generoId);
            }
        }
        return jdbc.query(SELECT_SAGA + "WHERE s.sagaid = ?", SAGA_MAPPER, id).get(0);
    }

    @Override
    public Optional<Autor> findAutor(int id) {
        return jdbc.query("SELECT autorid, nombre, apellidos, alias FROM autor WHERE autorid = ?", AUTOR_MAPPER, id)
                .stream().findFirst();
    }

    /** La columna alias no se toca: es la que une al autor con su usuario. */
    @Override
    public Autor updateNombreAutor(int id, String nombre) {
        jdbc.update("UPDATE autor SET nombre = ?, apellidos = NULL WHERE autorid = ?", nombre, id);
        return findAutor(id).orElseThrow();
    }
}
