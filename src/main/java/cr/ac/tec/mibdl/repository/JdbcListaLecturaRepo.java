package cr.ac.tec.mibdl.repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import cr.ac.tec.mibdl.data.ListaLectura;

@Repository
public class JdbcListaLecturaRepo implements ListaLecturaRepo {

    private static final String SELECT_LISTA = """
            SELECT ll.usuarioid, ll.libroid, l.titulo, ll.fecha_agregado, ll.prioridad
            FROM lista_lectura_futura ll
            JOIN libro l ON l.libroid = ll.libroid
            """;
    private static final String INSERT_ITEM = """
            INSERT INTO lista_lectura_futura (usuarioid, libroid, prioridad)
            VALUES (?, ?, ?)
            """;
    private static final String DELETE_ITEM = """
            DELETE FROM lista_lectura_futura
            WHERE usuarioid = ? AND libroid = ?
            """;
    private static final RowMapper<ListaLectura> LISTA_ROW_MAPPER = JdbcListaLecturaRepo::mapItem;

    private final JdbcTemplate jdbcTemplate;

    public JdbcListaLecturaRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ListaLectura> findByUsuarioId(Integer usuarioId) {
        return jdbcTemplate.query(
                SELECT_LISTA + " WHERE ll.usuarioid = ? ORDER BY ll.prioridad NULLS LAST, ll.fecha_agregado",
                LISTA_ROW_MAPPER, usuarioId);
    }

    @Override
    public Optional<ListaLectura> findOne(Integer usuarioId, Integer libroId) {
        return jdbcTemplate.query(
                        SELECT_LISTA + " WHERE ll.usuarioid = ? AND ll.libroid = ?",
                        LISTA_ROW_MAPPER, usuarioId, libroId)
                .stream()
                .findFirst();
    }

    @Override
    public void insert(ListaLectura item) {
        //base pone la fecha de hoy
        jdbcTemplate.update(INSERT_ITEM, item.getUsuarioId(), item.getLibroId(), item.getPrioridad());
    }

    @Override
    public int delete(Integer usuarioId, Integer libroId) {
        //devuelve cuántas filas se borraron 1 si existe, 0 no
        return jdbcTemplate.update(DELETE_ITEM, usuarioId, libroId);
    }

    private static ListaLectura mapItem(ResultSet resultSet, int rowNumber) throws SQLException {
        ListaLectura item = new ListaLectura();
        item.setUsuarioId(resultSet.getInt("usuarioid"));
        item.setLibroId(resultSet.getInt("libroid"));
        item.setTitulo(resultSet.getString("titulo"));
        Date fecha = resultSet.getDate("fecha_agregado");
        item.setFechaAgregado(fecha == null ? null : fecha.toLocalDate());
        item.setPrioridad(resultSet.getObject("prioridad", Integer.class));
        return item;
    }
}
