package cr.ac.tec.mibdl.repository;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/** Utilidades para leer columnas que pueden venir vacías (null). */
final class Filas {

    private Filas() {
    }

    static Integer entero(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? null : valor;
    }

    static LocalDate fecha(ResultSet rs, String columna) throws SQLException {
        return rs.getObject(columna, LocalDate.class);
    }

    static List<String> textos(ResultSet rs, String columna) throws SQLException {
        Array arreglo = rs.getArray(columna);
        if (arreglo == null) {
            return List.of();
        }
        return Arrays.asList((String[]) arreglo.getArray());
    }
}
