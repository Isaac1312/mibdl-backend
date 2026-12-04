package cr.ac.tec.mibdl.service;

import cr.ac.tec.mibdl.data.CambioProgreso;
import cr.ac.tec.mibdl.data.NuevaSesion;
import cr.ac.tec.mibdl.data.NuevoProgreso;
import cr.ac.tec.mibdl.data.PaginasMes;
import cr.ac.tec.mibdl.data.Progreso;
import cr.ac.tec.mibdl.data.Sesion;
import cr.ac.tec.mibdl.repository.ProgresoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ProgresoService {

    private static final List<String> ESTADOS = List.of("leyendo", "terminado", "abandonado", "pausado");

    private final ProgresoRepository progresoRepository;
    private final UsuarioService usuarioService;

    public ProgresoService(ProgresoRepository progresoRepository, UsuarioService usuarioService) {
        this.progresoRepository = progresoRepository;
        this.usuarioService = usuarioService;
    }

    public List<Progreso> listar(int usuarioId, String estado) {
        usuarioService.obtener(usuarioId);
        return progresoRepository.findByUsuario(usuarioId, estado);
    }

    public Progreso obtener(int usuarioId, int progresoId) {
        return progresoRepository.findOne(usuarioId, progresoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Progreso no encontrado"));
    }

    @Transactional
    public Progreso crear(int usuarioId, NuevoProgreso n) {
        usuarioService.obtener(usuarioId);
        if (n.versionId() == null || n.formatoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "versionId y formatoId son obligatorios");
        }
        LocalDate inicio = n.fechaInicio() != null ? n.fechaInicio() : LocalDate.now();
        int id = progresoRepository.insert(usuarioId, n.versionId(), n.formatoId(), inicio);
        return obtener(usuarioId, id);
    }

    @Transactional
    public Progreso actualizar(int usuarioId, int progresoId, CambioProgreso c) {
        Progreso actual = obtener(usuarioId, progresoId);
        if (c.estado() != null && !ESTADOS.contains(c.estado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Estado inválido. Valores permitidos: leyendo, terminado, abandonado, pausado");
        }
        LocalDate fin = c.fechaFin();
        // Un progreso terminado debe tener fecha de fin
        if ("terminado".equals(c.estado()) && fin == null && actual.fechaFin() == null) {
            fin = LocalDate.now();
        }
        progresoRepository.update(usuarioId, progresoId, c.estado(), c.calificacion(), fin);
        return obtener(usuarioId, progresoId);
    }

    public void eliminar(int usuarioId, int progresoId) {
        if (progresoRepository.delete(usuarioId, progresoId) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Progreso no encontrado");
        }
    }

    public List<Sesion> listarSesiones(int usuarioId, int progresoId) {
        obtener(usuarioId, progresoId);
        return progresoRepository.findSesiones(progresoId);
    }

    @Transactional
    public Sesion crearSesion(int usuarioId, int progresoId, NuevaSesion s) {
        obtener(usuarioId, progresoId);
        if (s.paginaInicio() == null || s.paginaFin() == null || s.minutos() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "paginaInicio, paginaFin y minutos son obligatorios");
        }
        LocalDate fecha = s.fecha() != null ? s.fecha() : LocalDate.now();
        return progresoRepository.insertSesion(progresoId, new NuevaSesion(fecha, s.paginaInicio(),
                s.paginaFin(), s.capituloAlcanzado(), s.minutos()));
    }

    public List<PaginasMes> estadisticasMensuales(int usuarioId) {
        usuarioService.obtener(usuarioId);
        return progresoRepository.paginasPorMes(usuarioId);
    }
}
