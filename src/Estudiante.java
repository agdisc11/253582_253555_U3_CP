/**
 * Entidad que representa al estudiante cuyo avance en la seriación se desea conocer.
 */
public class Estudiante {

    private final String nombre;
    private final String matricula;
    private final int cuatrimestreActual;

    public Estudiante(String nombre, String matricula, int cuatrimestreActual) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del estudiante no puede estar vacío.");
        }
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("La matrícula no puede estar vacía.");
        }
        if (cuatrimestreActual < Materia.CUATRIMESTRE_MIN
                || cuatrimestreActual > Materia.CUATRIMESTRE_MAX) {
            throw new IllegalArgumentException("El cuatrimestre actual debe estar entre "
                    + Materia.CUATRIMESTRE_MIN + " y " + Materia.CUATRIMESTRE_MAX + ".");
        }
        this.nombre = nombre.trim();
        this.matricula = matricula.trim();
        this.cuatrimestreActual = cuatrimestreActual;
    }

    public String getNombre() {
        return nombre;
    }

    public String getMatricula() {
        return matricula;
    }

    public int getCuatrimestreActual() {
        return cuatrimestreActual;
    }
}
