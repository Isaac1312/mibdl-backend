package cr.ac.tec.mibdl.data;

import java.time.LocalDate;

public record ListaFutura(Integer libroId, String titulo, String tipo, LocalDate fechaAgregado,
                          Integer prioridad) {
}
