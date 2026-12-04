package cr.ac.tec.mibdl.data;

<<<<<<< HEAD
public record Formato(Integer id, String nombre) {
=======
public class Formato {

    private Integer formatoId;
    private String nombre;

    public Integer getFormatoId() {
        return formatoId;
    }

    public void setFormatoId(Integer formatoId) {
        this.formatoId = formatoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

>>>>>>> e95964d1d26e12c527193492f29a1f1ee731afd3
}
