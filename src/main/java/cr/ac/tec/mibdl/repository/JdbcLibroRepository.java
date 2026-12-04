package cr.ac.tec.mibdl.repository;

import cr.ac.tec.mibdl.data.LibroPublicado;
import cr.ac.tec.mibdl.data.Libro;
import cr.ac.tec.mibdl.data.NuevaVersion;
import cr.ac.tec.mibdl.data.NuevoLibro;
import cr.ac.tec.mibdl.data.Version;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcLibroRepository implements LibroRepository {

    // Los géneros de un libro son los propios (libro_genero) más los de su saga (saga_genero)
    private static final String SELECT_LIBRO = """
            SELECT l.libroid, l.titulo, l.fecha_publicacion, l.total_capitulos,
                   l.tipoid, t.nombre AS tipo, l.sagaid, s.nombre AS saga, l.volumen,
                   ARRAY(SELECT trim(a.nombre || ' ' || coalesce(a.apellidos, ''))
                         FROM libro_autor la JOIN autor a ON a.autorid = la.autorid
                         WHERE la.libroid = l.libroid
                         ORDER BY 1) AS autores,
                   ARRAY(SELECT g.nombre FROM genero g
                         WHERE g.generoid IN (SELECT lg.generoid FROM libro_genero lg WHERE lg.libroid = l.libroid
                                              UNION
                                              SELECT sg.generoid FROM saga_genero sg WHERE sg.sagaid = l.sagaid)
                         ORDER BY 1) AS generos
            FROM libro l
            JOIN tipo t ON t.tipoid = l.tipoid
            LEFT JOIN saga s ON s.sagaid = l.sagaid
            """;

    private static final RowMapper<Libro> LIBRO_MAPPER = (rs, n) -> new Libro(
            rs.getInt("libroid"),
            rs.getString("titulo"),
            Filas.fecha(rs, "fecha_publicacion"),
            Filas.entero(rs, "total_capitulos"),
            rs.getInt("tipoid"),
            rs.getString("tipo"),
            Filas.entero(rs, "sagaid"),
            rs.getString("saga"),
            Filas.entero(rs, "volumen"),
            Filas.textos(rs, "autores"),
            Filas.textos(rs, "generos"));

    private static final RowMapper<Version> VERSION_MAPPER = (rs, n) -> new Version(
            rs.getInt("versionid"),
            rs.getInt("libroid"),
            rs.getString("editorial"),
            Filas.fecha(rs, "fecha_edicion"),
            Filas.entero(rs, "total_paginas"));

    private final JdbcTemplate jdbc;

    public JdbcLibroRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Libro> findAll() {
        // El catálogo solo muestra libros con autor: los retirados ya no tienen
        return jdbc.query(SELECT_LIBRO + "WHERE EXISTS (SELECT 1 FROM libro_autor x WHERE x.libroid = l.libroid) "
                + "ORDER BY l.titulo", LIBRO_MAPPER);
    }

    @Override
    public Optional<Libro> findById(int id) {
        return jdbc.query(SELECT_LIBRO + "WHERE l.libroid = ?", LIBRO_MAPPER, id).stream().findFirst();
    }

    @Override
    public int insert(NuevoLibro l) {
        Integer id = jdbc.queryForObject(
                "INSERT INTO libro (titulo, fecha_publicacion, total_capitulos, tipoid, sagaid, volumen) "
                        + "VALUES (?, ?, ?, ?, ?, ?) RETURNING libroid",
                Integer.class, l.titulo(), l.fechaPublicacion(), l.totalCapitulos(), l.tipoId(),
                l.sagaId(), l.volumen());
        return id;
    }

    @Override
    public void addAutor(int libroId, int autorId) {
        jdbc.update("INSERT INTO libro_autor (libroid, autorid) VALUES (?, ?)", libroId, autorId);
    }

    @Override
    public void addGenero(int libroId, int generoId) {
        jdbc.update("INSERT INTO libro_genero (libroid, generoid) VALUES (?, ?)", libroId, generoId);
    }

    @Override
    public List<Version> findVersiones(int libroId) {
        return jdbc.query(
                "SELECT versionid, libroid, editorial, fecha_edicion, total_paginas FROM version "
                        + "WHERE libroid = ? ORDER BY fecha_edicion, versionid",
                VERSION_MAPPER, libroId);
    }

    @Override
    public Version saveVersion(int libroId, NuevaVersion v) {
        Integer id = jdbc.queryForObject(
                "INSERT INTO version (libroid, editorial, fecha_edicion, total_paginas) "
                        + "VALUES (?, ?, ?, ?) RETURNING versionid",
                Integer.class, libroId, v.editorial(), v.fechaEdicion(), v.totalPaginas());
        return new Version(id, libroId, v.editorial(), v.fechaEdicion(), v.totalPaginas());
    }

    @Override
    public List<LibroPublicado> findPublicados(int autorId) {
        return jdbc.query("""
                SELECT l.libroid, l.titulo, l.fecha_publicacion, l.total_capitulos, t.nombre AS tipo,
                       s.nombre AS saga, l.volumen,
                       ARRAY(SELECT g.nombre FROM genero g
                             WHERE g.generoid IN (SELECT lg.generoid FROM libro_genero lg WHERE lg.libroid = l.libroid
                                                  UNION
                                                  SELECT sg.generoid FROM saga_genero sg WHERE sg.sagaid = l.sagaid)
                             ORDER BY 1) AS generos,
                       v.editorial, v.total_paginas,
                       (SELECT count(DISTINCT p.usuarioid) FROM progreso p
                        JOIN version pv ON pv.versionid = p.versionid
                        WHERE pv.libroid = l.libroid) AS lectores
                FROM libro l
                JOIN libro_autor la ON la.libroid = l.libroid
                JOIN tipo t ON t.tipoid = l.tipoid
                LEFT JOIN saga s ON s.sagaid = l.sagaid
                LEFT JOIN version v ON v.versionid = (SELECT min(versionid) FROM version WHERE libroid = l.libroid)
                WHERE la.autorid = ?
                ORDER BY l.libroid DESC
                """,
                (rs, n) -> new LibroPublicado(
                        rs.getInt("libroid"),
                        rs.getString("titulo"),
                        Filas.fecha(rs, "fecha_publicacion"),
                        Filas.entero(rs, "total_capitulos"),
                        rs.getString("tipo"),
                        rs.getString("saga"),
                        Filas.entero(rs, "volumen"),
                        Filas.textos(rs, "generos"),
                        rs.getString("editorial"),
                        Filas.entero(rs, "total_paginas"),
                        rs.getInt("lectores")),
                autorId);
    }

    @Override
    public boolean esDelAutor(int libroId, int autorId) {
        Integer n = jdbc.queryForObject("SELECT count(*) FROM libro_autor WHERE libroid = ? AND autorid = ?",
                Integer.class, libroId, autorId);
        return n != null && n > 0;
    }

    @Override
    public int contarLectores(int libroId) {
        Integer n = jdbc.queryForObject(
                "SELECT count(DISTINCT p.usuarioid) FROM progreso p "
                        + "JOIN version v ON v.versionid = p.versionid WHERE v.libroid = ?",
                Integer.class, libroId);
        return n == null ? 0 : n;
    }

    /** ON DELETE CASCADE borra version, libro_autor, libro_genero y lista_lectura_futura. */
    @Override
    public void delete(int libroId) {
        jdbc.update("DELETE FROM libro WHERE libroid = ?", libroId);
    }

    @Override
    public void retirar(int libroId) {
        jdbc.update("DELETE FROM libro_autor WHERE libroid = ?", libroId);
        jdbc.update("DELETE FROM libro_genero WHERE libroid = ?", libroId);
        jdbc.update("DELETE FROM lista_lectura_futura WHERE libroid = ?", libroId);
    }
}
