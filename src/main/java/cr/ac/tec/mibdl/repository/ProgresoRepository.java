package cr.ac.tec.mibdl.repository;

import cr.ac.tec.mibdl.data.NuevaSesion;
import cr.ac.tec.mibdl.data.PaginasMes;
import cr.ac.tec.mibdl.data.Progreso;
import cr.ac.tec.mibdl.data.Sesion;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Progreso de lectura, sus sesiones y las estadísticas por mes. */
public interface ProgresoRepository {
    /** Si estado es null devuelve todos los progresos del usuario. */
    List<Progreso> findByUsuario(int usuarioId, String estado);

    Optional<Progreso> findOne(int usuarioId, int progresoId);

    int insert(int usuarioId, int versionId, int formatoId, LocalDate fechaInicio);

    /** Los parámetros null no cambian el valor actual. Devuelve las filas afectadas. */
    int update(int usuarioId, int progresoId, String estado, Integer calificacion, LocalDate fechaFin);

    int delete(int usuarioId, int progresoId);

    List<Sesion> findSesiones(int progresoId);

    Sesion insertSesion(int progresoId, NuevaSesion sesion);

    List<PaginasMes> paginasPorMes(int usuarioId);
}
