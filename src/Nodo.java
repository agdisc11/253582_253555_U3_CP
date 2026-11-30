/**
 * Nodo del árbol binario. Guarda una materia y las (máximo dos)
 * materias que se abren al acreditarla: hijo izquierdo e hijo derecho.
 */
public class Nodo {

    private final Materia materia;
    private Nodo izquierdo;
    private Nodo derecho;

    public Nodo(Materia materia) {
        this.materia = materia;
    }

    public Materia getMateria() {
        return materia;
    }

    public Nodo getIzquierdo() {
        return izquierdo;
    }

    public void setIzquierdo(Nodo izquierdo) {
        this.izquierdo = izquierdo;
    }

    public Nodo getDerecho() {
        return derecho;
    }

    public void setDerecho(Nodo derecho) {
        this.derecho = derecho;
    }

    public boolean esHoja() {
        return izquierdo == null && derecho == null;
    }
}
