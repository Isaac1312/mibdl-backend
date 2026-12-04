package cr.ac.tec.mibdl.controller;

import cr.ac.tec.mibdl.data.CambioProgreso;
import cr.ac.tec.mibdl.data.NuevaSesion;
import cr.ac.tec.mibdl.data.NuevoProgreso;
import cr.ac.tec.mibdl.data.PaginasMes;
import cr.ac.tec.mibdl.data.Progreso;
import cr.ac.tec.mibdl.data.Sesion;
import cr.ac.tec.mibdl.service.ProgresoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios/{usuarioId}")
public class ProgresosController {

    private final ProgresoService progresoService;

    public ProgresosController(ProgresoService progresoService) {
        this.progresoService = progresoService;
    }

    @GetMapping("/progresos")
    public List<Progreso> listar(@PathVariable("usuarioId") int usuarioId,
                                 @RequestParam(name = "estado", required = false) String estado) {
        return progresoService.listar(usuarioId, estado);
    }

    @PostMapping("/progresos")
    @ResponseStatus(HttpStatus.CREATED)
    public Progreso crear(@PathVariable("usuarioId") int usuarioId, @RequestBody NuevoProgreso progreso) {
        return progresoService.crear(usuarioId, progreso);
    }

    @PatchMapping("/progresos/{progresoId}")
    public Progreso actualizar(@PathVariable("usuarioId") int usuarioId,
                               @PathVariable("progresoId") int progresoId,
                               @RequestBody CambioProgreso cambio) {
        return progresoService.actualizar(usuarioId, progresoId, cambio);
    }

    @DeleteMapping("/progresos/{progresoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable("usuarioId") int usuarioId, @PathVariable("progresoId") int progresoId) {
        progresoService.eliminar(usuarioId, progresoId);
    }

    @GetMapping("/progresos/{progresoId}/sesiones")
    public List<Sesion> sesiones(@PathVariable("usuarioId") int usuarioId,
                                 @PathVariable("progresoId") int progresoId) {
        return progresoService.listarSesiones(usuarioId, progresoId);
    }

    @PostMapping("/progresos/{progresoId}/sesiones")
    @ResponseStatus(HttpStatus.CREATED)
    public Sesion crearSesion(@PathVariable("usuarioId") int usuarioId,
                              @PathVariable("progresoId") int progresoId,
                              @RequestBody NuevaSesion sesion) {
        return progresoService.crearSesion(usuarioId, progresoId, sesion);
    }

    @GetMapping("/estadisticas/mensual")
    public List<PaginasMes> mensual(@PathVariable("usuarioId") int usuarioId) {
        return progresoService.estadisticasMensuales(usuarioId);
    }
}
