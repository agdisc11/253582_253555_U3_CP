import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;
import java.util.function.Function;

/**
 * Árbol binario implementado de forma "artesanal" (con nodos enlazados).
 * La raíz es la materia que abre la seriación y cada nodo puede abrir
 * como máximo dos materias posteriores (hijo izquierdo y derecho).
 */
public class ArbolSeriacion {

    /** Posición en la que se coloca una materia respecto a su prerrequisito. */
    public enum Lado { IZQUIERDO, DERECHO }

    private Nodo raiz;

    public boolean estaVacio() {
        return raiz == null;
    }

    public void vaciar() {
        raiz = null;
    }

    // ---------------------------------------------------------------- INSERCIÓN

    public void insertarRaiz(Materia materia) {
        if (raiz != null) {
            throw new IllegalStateException("El árbol ya tiene materia raíz: "
                    + raiz.getMateria().getNombre());
        }
        raiz = new Nodo(materia);
    }

    /** Inserta una materia como hija (izquierda o derecha) de su prerrequisito. */
    public void insertar(String clavePrerrequisito, Materia materia, Lado lado) {
        if (raiz == null) {
            throw new IllegalStateException("Primero registre la materia raíz.");
        }
        if (buscarNodo(raiz, materia.getClave()) != null) {
            throw new IllegalArgumentException("Ya existe una materia con la clave "
                    + materia.getClave() + ".");
        }
        Nodo padre = buscarNodo(raiz, normalizar(clavePrerrequisito));
        if (padre == null) {
            throw new NoSuchElementException("No existe la materia prerrequisito con clave "
                    + normalizar(clavePrerrequisito) + ".");
        }
        if (lado == Lado.IZQUIERDO) {
            if (padre.getIzquierdo() != null) {
                throw new IllegalStateException("La posición izquierda de "
                        + padre.getMateria().getClave() + " ya está ocupada por "
                        + padre.getIzquierdo().getMateria().getClave() + ".");
            }
            padre.setIzquierdo(new Nodo(materia));
        } else {
            if (padre.getDerecho() != null) {
                throw new IllegalStateException("La posición derecha de "
                        + padre.getMateria().getClave() + " ya está ocupada por "
                        + padre.getDerecho().getMateria().getClave() + ".");
            }
            padre.setDerecho(new Nodo(materia));
        }
    }

    // ------------------------------------------------------------------ BÚSQUEDA

    public Materia buscar(String clave) {
        Nodo nodo = buscarNodo(raiz, normalizar(clave));
        return nodo == null ? null : nodo.getMateria();
    }

    private Nodo buscarNodo(Nodo actual, String clave) {
        if (actual == null) {
            return null;
        }
        if (actual.getMateria().getClave().equals(clave)) {
            return actual;
        }
        Nodo encontrado = buscarNodo(actual.getIzquierdo(), clave);
        return encontrado != null ? encontrado : buscarNodo(actual.getDerecho(), clave);
    }

    // ---------------------------------------------------------------- RECORRIDOS

    public List<Materia> preorden() {
        List<Materia> lista = new ArrayList<>();
        preorden(raiz, lista);
        return lista;
    }

    private void preorden(Nodo nodo, List<Materia> lista) {
        if (nodo == null) return;
        lista.add(nodo.getMateria());          // raíz
        preorden(nodo.getIzquierdo(), lista);  // izquierda
        preorden(nodo.getDerecho(), lista);    // derecha
    }

    public List<Materia> inorden() {
        List<Materia> lista = new ArrayList<>();
        inorden(raiz, lista);
        return lista;
    }

    private void inorden(Nodo nodo, List<Materia> lista) {
        if (nodo == null) return;
        inorden(nodo.getIzquierdo(), lista);   // izquierda
        lista.add(nodo.getMateria());          // raíz
        inorden(nodo.getDerecho(), lista);     // derecha
    }

    public List<Materia> postorden() {
        List<Materia> lista = new ArrayList<>();
        postorden(raiz, lista);
        return lista;
    }

    private void postorden(Nodo nodo, List<Materia> lista) {
        if (nodo == null) return;
        postorden(nodo.getIzquierdo(), lista); // izquierda
        postorden(nodo.getDerecho(), lista);   // derecha
        lista.add(nodo.getMateria());          // raíz
    }

    /** Recorrido por niveles (en anchura) usando una cola. */
    public List<List<Materia>> porNiveles() {
        List<List<Materia>> niveles = new ArrayList<>();
        if (raiz == null) return niveles;
        Queue<Nodo> cola = new ArrayDeque<>();
        cola.add(raiz);
        while (!cola.isEmpty()) {
            int tamanio = cola.size();
            List<Materia> nivel = new ArrayList<>();
            for (int i = 0; i < tamanio; i++) {
                Nodo nodo = cola.poll();
                nivel.add(nodo.getMateria());
                if (nodo.getIzquierdo() != null) cola.add(nodo.getIzquierdo());
                if (nodo.getDerecho() != null) cola.add(nodo.getDerecho());
            }
            niveles.add(nivel);
        }
        return niveles;
    }

    // ------------------------------------------------------- SERIACIÓN (RUTAS)

    /** Devuelve la cadena de prerrequisitos desde la raíz hasta la materia indicada. */
    public List<Materia> rutaPrerrequisitos(String clave) {
        List<Materia> ruta = new ArrayList<>();
        if (!construirRuta(raiz, normalizar(clave), ruta)) {
            throw new NoSuchElementException("No existe la materia con clave "
                    + normalizar(clave) + ".");
        }
        return ruta;
    }

    private boolean construirRuta(Nodo nodo, String clave, List<Materia> ruta) {
        if (nodo == null) return false;
        ruta.add(nodo.getMateria());
        if (nodo.getMateria().getClave().equals(clave)
                || construirRuta(nodo.getIzquierdo(), clave, ruta)
                || construirRuta(nodo.getDerecho(), clave, ruta)) {
            return true;
        }
        ruta.remove(ruta.size() - 1); // retroceso: no estaba en esta rama
        return false;
    }

    // ------------------------------------------------------------- ELIMINACIÓN

    /** Elimina una materia y todas las que dependen de ella. Devuelve cuántas se eliminaron. */
    public int eliminar(String clave) {
        String c = normalizar(clave);
        Nodo objetivo = buscarNodo(raiz, c);
        if (objetivo == null) {
            throw new NoSuchElementException("No existe la materia con clave " + c + ".");
        }
        int eliminadas = contarNodos(objetivo);
        if (objetivo == raiz) {
            raiz = null;
        } else {
            Nodo padre = buscarPadre(raiz, c);
            if (padre.getIzquierdo() == objetivo) padre.setIzquierdo(null);
            else padre.setDerecho(null);
        }
        return eliminadas;
    }

    private Nodo buscarPadre(Nodo actual, String clave) {
        if (actual == null) return null;
        for (Nodo hijo : new Nodo[]{actual.getIzquierdo(), actual.getDerecho()}) {
            if (hijo != null && hijo.getMateria().getClave().equals(clave)) return actual;
        }
        Nodo padre = buscarPadre(actual.getIzquierdo(), clave);
        return padre != null ? padre : buscarPadre(actual.getDerecho(), clave);
    }

    // -------------------------------------------------------------- MÉTRICAS

    public int contarNodos() {
        return contarNodos(raiz);
    }

    private int contarNodos(Nodo nodo) {
        if (nodo == null) return 0;
        return 1 + contarNodos(nodo.getIzquierdo()) + contarNodos(nodo.getDerecho());
    }

    /** Hojas = materias terminales: no abren ninguna otra materia. */
    public int contarHojas() {
        return contarHojas(raiz);
    }

    private int contarHojas(Nodo nodo) {
        if (nodo == null) return 0;
        if (nodo.esHoja()) return 1;
        return contarHojas(nodo.getIzquierdo()) + contarHojas(nodo.getDerecho());
    }

    public int altura() {
        return altura(raiz);
    }

    private int altura(Nodo nodo) {
        if (nodo == null) return 0;
        return 1 + Math.max(altura(nodo.getIzquierdo()), altura(nodo.getDerecho()));
    }

    // ------------------------------------------------------------ DIBUJO

    /** Dibuja el árbol en texto; la función permite anteponer una etiqueta a cada materia. */
    public String dibujar(Function<Materia, String> etiqueta) {
        if (raiz == null) return "(árbol vacío)\n";
        StringBuilder sb = new StringBuilder();
        dibujar(raiz, "", "", true, true, etiqueta, sb);
        return sb.toString();
    }

    private void dibujar(Nodo nodo, String prefijo, String lado, boolean esUltimo,
                         boolean esRaiz, Function<Materia, String> etiqueta, StringBuilder sb) {
        Materia m = nodo.getMateria();
        sb.append(prefijo).append(esRaiz ? "" : (esUltimo ? "`-" : "|-")).append(lado)
          .append(etiqueta.apply(m)).append(m.getClave()).append(" - ")
          .append(m.getNombre()).append(" (C").append(m.getCuatrimestre()).append(")\n");
        String nuevoPrefijo = prefijo + (esRaiz ? "" : (esUltimo ? "      " : "|     "));
        Nodo izq = nodo.getIzquierdo();
        Nodo der = nodo.getDerecho();
        if (izq != null) dibujar(izq, nuevoPrefijo, "(I) ", der == null, false, etiqueta, sb);
        if (der != null) dibujar(der, nuevoPrefijo, "(D) ", true, false, etiqueta, sb);
    }

    private static String normalizar(String clave) {
        return clave == null ? "" : clave.trim().toUpperCase();
    }
}
