package cr.ac.tec.mibdl.data;

/** Datos para registrar un usuario. */
public record NuevoUsuario(String nombreUsuario, String nombre, String apellidos,
                           String correo, String contrasena) {
}
