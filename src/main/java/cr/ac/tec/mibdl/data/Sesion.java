package cr.ac.tec.mibdl.data;

import java.time.LocalDate;

public record Sesion(Integer progresoId, Integer numSesion, LocalDate fecha, Integer paginaInicio,
                     Integer paginaFin, Integer capituloAlcanzado, Integer minutos) {
}
