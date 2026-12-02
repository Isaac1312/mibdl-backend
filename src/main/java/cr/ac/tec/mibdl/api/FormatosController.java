package cr.ac.tec.mibdl.api;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cr.ac.tec.mibdl.data.Formato;
import cr.ac.tec.mibdl.service.FormatoServ;

@RestController
@RequestMapping("/api/v1/formatos")
public class FormatosController {

    private final FormatoServ formatoService;

    public FormatosController(FormatoServ formatoService) {
        this.formatoService = formatoService;
    }

    @GetMapping
    public List<Formato> getAllFormatos() {
        return formatoService.getAllFormatos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Formato> getFormatoById(@PathVariable Integer id) {
        return formatoService.getFormatoById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}