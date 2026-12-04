package cr.ac.tec.mibdl.config;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/** Convierte las excepciones en respuestas JSON con el campo "message". */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> estado(ResponseStatusException e) {
        String mensaje = e.getReason() == null ? "Error" : e.getReason();
        return ResponseEntity.status(e.getStatusCode().value()).body(Map.of("message", mensaje));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Map<String, String>> duplicado(DuplicateKeyException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT.value())
                .body(Map.of("message", "Ya existe un registro con esos datos (por ejemplo, el nombre de usuario o el correo)"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> integridad(DataIntegrityViolationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST.value())
                .body(Map.of("message", "Los datos no cumplen las restricciones (revise referencias, fechas y rangos)"));
    }
}
