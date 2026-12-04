package cr.ac.tec.mibdl.data;

import java.time.LocalDate;

/** Usuario tal como se devuelve al cliente (sin contraseña). */
public record Usuario(Integer id, String nombreUsuario, String nombre, String apellidos,
                      String correo, LocalDate fechaRegistro) {
}
