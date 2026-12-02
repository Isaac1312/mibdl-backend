package cr.ac.tec.mibdl.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import cr.ac.tec.mibdl.data.Formato;

@Repository
public class JdbcFormatoRepo implements FormatoRepo {

    private static final String SELECT_COLUMNS = "formatoid, nombre";
    private static final RowMapper<Formato> FORMATO_ROW_MAPPER = JdbcFormatoRepo::mapFormato;

    private final JdbcTemplate jdbcTemplate;

    public JdbcFormatoRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Formato> findAll() {
        return jdbcTemplate.query(
                "SELECT " + SELECT_COLUMNS + " FROM formato ORDER BY formatoid",
                FORMATO_ROW_MAPPER);
    }

    @Override
    public Optional<Formato> findById(Integer id) {
        return jdbcTemplate.query(
                        "SELECT " + SELECT_COLUMNS + " FROM formato WHERE formatoid = ?",
                        FORMATO_ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    private static Formato mapFormato(ResultSet resultSet, int rowNumber) throws SQLException {
        Formato formato = new Formato();
        formato.setFormatoId(resultSet.getInt("formatoid"));
        formato.setNombre(resultSet.getString("nombre"));
        return formato;
    }
}