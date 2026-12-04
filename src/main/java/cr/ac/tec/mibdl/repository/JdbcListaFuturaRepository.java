package cr.ac.tec.mibdl.repository;

import cr.ac.tec.mibdl.data.ListaFutura;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcListaFuturaRepository implements ListaFuturaRepository {

    private final JdbcTemplate jdbc;

    public JdbcListaFuturaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<ListaFutura> findByUsuario(int usuarioId) {
        return jdbc.query("""
                        SELECT l.libroid, l.titulo, t.nombre AS tipo, f.fecha_agregado, f.prioridad
                        FROM lista_lectura_futura f
                        JOIN libro l ON l.libroid = f.libroid
                        JOIN tipo t ON t.tipoid = l.tipoid
                        WHERE f.usuarioid = ?
                        ORDER BY f.prioridad NULLS LAST, f.fecha_agregado
                        """,
                (rs, n) -> new ListaFutura(rs.getInt("libroid"), rs.getString("titulo"), rs.getString("tipo"),
                        Filas.fecha(rs, "fecha_agregado"), Filas.entero(rs, "prioridad")),
                usuarioId);
    }

    @Override
    public void add(int usuarioId, int libroId, Integer prioridad) {
        jdbc.update("INSERT INTO lista_lectura_futura (usuarioid, libroid, prioridad) VALUES (?, ?, ?)",
                usuarioId, libroId, prioridad);
    }

    @Override
    public int delete(int usuarioId, int libroId) {
        return jdbc.update("DELETE FROM lista_lectura_futura WHERE usuarioid = ? AND libroid = ?",
                usuarioId, libroId);
    }
}
