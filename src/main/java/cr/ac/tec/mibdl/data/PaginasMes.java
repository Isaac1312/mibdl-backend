package cr.ac.tec.mibdl.data;

/** Una fila de la vista vw_paginas_por_mes. */
public record PaginasMes(Integer anio, Integer mes, Integer numSesiones, Integer librosDistintos,
                         Integer paginasLeidas, Integer minutosTotales) {
}
