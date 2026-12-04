package cr.ac.tec.mibdl.data;

import java.time.LocalDate;

public record NuevaVersion(String editorial, LocalDate fechaEdicion, Integer totalPaginas) {
}
