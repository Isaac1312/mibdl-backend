package cr.ac.tec.mibdl.data;

import java.time.LocalDate;

public record NuevaSesion(LocalDate fecha, Integer paginaInicio, Integer paginaFin,
                          Integer capituloAlcanzado, Integer minutos) {
}
