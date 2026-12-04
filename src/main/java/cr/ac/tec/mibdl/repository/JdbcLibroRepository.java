package cr.ac.tec.mibdl.repository;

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
        return jdbc.query(SELECT_LIBRO + "ORDER BY l.titulo", LIBRO_MAPPER);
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
}
