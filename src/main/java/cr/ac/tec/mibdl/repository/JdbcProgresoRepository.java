package cr.ac.tec.mibdl.repository;

import cr.ac.tec.mibdl.data.NuevaSesion;
import cr.ac.tec.mibdl.data.PaginasMes;
import cr.ac.tec.mibdl.data.Progreso;
import cr.ac.tec.mibdl.data.Sesion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcProgresoRepository implements ProgresoRepository {

    // vw_progreso_lectura ya calcula las páginas leídas y el porcentaje leído
    private static final String SELECT_PROGRESO = """
            SELECT progresoid, usuarioid, titulo, tipo, saga, volumen, editorial, total_paginas,
                   formato, estado, fecha_inicio, fecha_fin, calificacion,
                   paginas_leidas, minutos_totales, porcentaje_leido
            FROM vw_progreso_lectura
            WHERE usuarioid = ?
            """;

    private static final String ORDEN = " ORDER BY fecha_inicio DESC NULLS LAST, progresoid DESC";

    private static final RowMapper<Progreso> PROGRESO_MAPPER = (rs, n) -> new Progreso(
            rs.getInt("progresoid"),
            rs.getInt("usuarioid"),
            rs.getString("titulo"),
            rs.getString("tipo"),
            rs.getString("saga"),
            Filas.entero(rs, "volumen"),
            rs.getString("editorial"),
            Filas.entero(rs, "total_paginas"),
            rs.getString("formato"),
            rs.getString("estado"),
            Filas.fecha(rs, "fecha_inicio"),
            Filas.fecha(rs, "fecha_fin"),
            Filas.entero(rs, "calificacion"),
            Filas.entero(rs, "paginas_leidas"),
            Filas.entero(rs, "minutos_totales"),
            rs.getBigDecimal("porcentaje_leido"));

    private static final RowMapper<Sesion> SESION_MAPPER = (rs, n) -> new Sesion(
            rs.getInt("progresoid"),
            rs.getInt("num_sesion"),
            Filas.fecha(rs, "fecha"),
            Filas.entero(rs, "pagina_inicio"),
            Filas.entero(rs, "pagina_fin"),
            Filas.entero(rs, "capitulo_alcanzado"),
            Filas.entero(rs, "minutos"));

    private final JdbcTemplate jdbc;

    public JdbcProgresoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Progreso> findByUsuario(int usuarioId, String estado) {
        if (estado == null) {
            return jdbc.query(SELECT_PROGRESO + ORDEN, PROGRESO_MAPPER, usuarioId);
        }
        return jdbc.query(SELECT_PROGRESO + "AND estado = ?" + ORDEN, PROGRESO_MAPPER, usuarioId, estado);
    }

    @Override
    public Optional<Progreso> findOne(int usuarioId, int progresoId) {
        return jdbc.query(SELECT_PROGRESO + "AND progresoid = ?", PROGRESO_MAPPER, usuarioId, progresoId)
                .stream().findFirst();
    }

    @Override
    public int insert(int usuarioId, int versionId, int formatoId, LocalDate fechaInicio) {
        Integer id = jdbc.queryForObject(
                "INSERT INTO progreso (usuarioid, versionid, formatoid, fecha_inicio) "
                        + "VALUES (?, ?, ?, ?) RETURNING progresoid",
                Integer.class, usuarioId, versionId, formatoId, fechaInicio);
        return id;
    }

    @Override
    public int update(int usuarioId, int progresoId, String estado, Integer calificacion, LocalDate fechaFin) {
        return jdbc.update(
                "UPDATE progreso SET estado = coalesce(?, estado), calificacion = coalesce(?, calificacion), "
                        + "fecha_fin = coalesce(?, fecha_fin) WHERE progresoid = ? AND usuarioid = ?",
                estado, calificacion, fechaFin, progresoId, usuarioId);
    }

    @Override
    public int delete(int usuarioId, int progresoId) {
        // Las sesiones se borran solas (ON DELETE CASCADE)
        return jdbc.update("DELETE FROM progreso WHERE progresoid = ? AND usuarioid = ?", progresoId, usuarioId);
    }

    @Override
    public List<Sesion> findSesiones(int progresoId) {
        return jdbc.query(
                "SELECT progresoid, num_sesion, fecha, pagina_inicio, pagina_fin, capitulo_alcanzado, minutos "
                        + "FROM sesion_lectura WHERE progresoid = ? ORDER BY num_sesion",
                SESION_MAPPER, progresoId);
    }

    @Override
    public Sesion insertSesion(int progresoId, NuevaSesion s) {
        // num_sesion es el siguiente número dentro de este progreso (entidad débil)
        Integer num = jdbc.queryForObject(
                "INSERT INTO sesion_lectura (progresoid, num_sesion, fecha, pagina_inicio, pagina_fin, "
                        + "capitulo_alcanzado, minutos) "
                        + "VALUES (?, (SELECT coalesce(max(num_sesion), 0) + 1 FROM sesion_lectura WHERE progresoid = ?), "
                        + "?, ?, ?, ?, ?) RETURNING num_sesion",
                Integer.class, progresoId, progresoId, s.fecha(), s.paginaInicio(), s.paginaFin(),
                s.capituloAlcanzado(), s.minutos());
        return new Sesion(progresoId, num, s.fecha(), s.paginaInicio(), s.paginaFin(),
                s.capituloAlcanzado(), s.minutos());
    }

    @Override
    public List<PaginasMes> paginasPorMes(int usuarioId) {
        return jdbc.query(
                "SELECT anio, mes, num_sesiones, libros_distintos, paginas_leidas, minutos_totales "
                        + "FROM vw_paginas_por_mes WHERE usuarioid = ? ORDER BY anio DESC, mes DESC",
                (rs, n) -> new PaginasMes(rs.getInt("anio"), rs.getInt("mes"), rs.getInt("num_sesiones"),
                        rs.getInt("libros_distintos"), Filas.entero(rs, "paginas_leidas"),
                        Filas.entero(rs, "minutos_totales")),
                usuarioId);
    }
}
