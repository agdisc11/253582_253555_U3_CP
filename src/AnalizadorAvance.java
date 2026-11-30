import java.util.ArrayList;
import java.util.List;

/**
 * Clase de proceso: dado el cuatrimestre actual de un estudiante, recorre el
 * árbol de seriación y determina qué materias ya cursó, cuáles cursa y cuáles le faltan.
 */
public class AnalizadorAvance {

    public enum Estado { CURSADA, EN_CURSO, POR_CURSAR }

    /** Resultado del análisis del avance de un estudiante. */
    public record Reporte(Estudiante estudiante, List<Materia> cursadas,
                          List<Materia> enCurso, List<Materia> porCursar) {

        public int total() {
            return cursadas.size() + enCurso.size() + porCursar.size();
        }

        public double porcentajeAvance() {
            return total() == 0 ? 0 : cursadas.size() * 100.0 / total();
        }
    }

    private final ArbolSeriacion arbol;

    public AnalizadorAvance(ArbolSeriacion arbol) {
        this.arbol = arbol;
    }

    /** Estado de una materia respecto al cuatrimestre actual del estudiante. */
    public Estado estadoDe(Materia materia, Estudiante estudiante) {
        int actual = estudiante.getCuatrimestreActual();
        if (materia.getCuatrimestre() < actual) return Estado.CURSADA;
        if (materia.getCuatrimestre() == actual) return Estado.EN_CURSO;
        return Estado.POR_CURSAR;
    }

    /** Recorre el árbol en preorden (siguiendo la seriación) y clasifica cada materia. */
    public Reporte analizar(Estudiante estudiante) {
        if (arbol.estaVacio()) {
            throw new IllegalStateException("No hay materias registradas en la seriación.");
        }
        List<Materia> cursadas = new ArrayList<>();
        List<Materia> enCurso = new ArrayList<>();
        List<Materia> porCursar = new ArrayList<>();
        for (Materia m : arbol.preorden()) {
            switch (estadoDe(m, estudiante)) {
                case CURSADA -> cursadas.add(m);
                case EN_CURSO -> enCurso.add(m);
                default -> porCursar.add(m);
            }
        }
        return new Reporte(estudiante, cursadas, enCurso, porCursar);
    }

    /** Árbol dibujado con una marca de estado: [X] cursada, [>] en curso, [ ] por cursar. */
    public String arbolConEstados(Estudiante estudiante) {
        return arbol.dibujar(m -> switch (estadoDe(m, estudiante)) {
            case CURSADA -> "[X] ";
            case EN_CURSO -> "[>] ";
            default -> "[ ] ";
        });
    }
}
