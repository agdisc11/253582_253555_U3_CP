/**
 * Entidad que representa una materia del plan de estudios.
 * Cada materia se define por su clave, su nombre y el cuatrimestre en que se imparte.
 */
public class Materia {

    public static final int CUATRIMESTRE_MIN = 1;
    public static final int CUATRIMESTRE_MAX = 10;

    private final String clave;
    private final String nombre;
    private final int cuatrimestre;

    public Materia(String clave, String nombre, int cuatrimestre) {
        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException("La clave de la materia no puede estar vacía.");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la materia no puede estar vacío.");
        }
        if (cuatrimestre < CUATRIMESTRE_MIN || cuatrimestre > CUATRIMESTRE_MAX) {
            throw new IllegalArgumentException("El cuatrimestre debe estar entre "
                    + CUATRIMESTRE_MIN + " y " + CUATRIMESTRE_MAX + ".");
        }
        this.clave = clave.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.cuatrimestre = cuatrimestre;
    }

    public String getClave() {
        return clave;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCuatrimestre() {
        return cuatrimestre;
    }

    @Override
    public String toString() {
        return String.format("%-5s %-52s Cuatrimestre %d", clave, nombre, cuatrimestre);
    }
}
