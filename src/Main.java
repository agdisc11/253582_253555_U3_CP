import java.util.List;
import java.util.Scanner;

/**
 * Clase principal: menú de consola para administrar la seriación de materias
 * (árbol binario) y consultar el avance de un estudiante.
 */
public class Main {

    private static final Scanner ENTRADA = new Scanner(System.in);
    /** Con -Deco=true se repite lo leído (útil al ejecutar con la entrada redirigida). */
    private static final boolean ECO = Boolean.getBoolean("eco");

    private static final ArbolSeriacion arbol = new ArbolSeriacion();
    private static final AnalizadorAvance analizador = new AnalizadorAvance(arbol);

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("  SERIACIÓN DE MATERIAS - ING. EN TECNOLOGÍAS DE LA INFO. ");
        System.out.println("          Estructura de datos: ÁRBOL BINARIO               ");
        System.out.println("==========================================================");
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ", 0, 9);
            try {
                switch (opcion) {
                    case 1 -> cargarPlanEjemplo();
                    case 2 -> registrarRaiz();
                    case 3 -> registrarSeriada();
                    case 4 -> buscarMateria();
                    case 5 -> mostrarRecorridos();
                    case 6 -> System.out.print(arbol.dibujar(m -> ""));
                    case 7 -> mostrarRuta();
                    case 8 -> analizarAvance();
                    case 9 -> eliminarMateria();
                    case 0 -> System.out.println("Fin del programa.");
                }
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("----------------------- MENÚ -----------------------");
        System.out.println("1. Cargar plan de estudios de ejemplo");
        System.out.println("2. Registrar materia raíz");
        System.out.println("3. Registrar materia seriada (hija de un prerrequisito)");
        System.out.println("4. Buscar materia por clave");
        System.out.println("5. Mostrar recorridos y estadísticas del árbol");
        System.out.println("6. Mostrar árbol de seriación");
        System.out.println("7. Consultar ruta de prerrequisitos de una materia");
        System.out.println("8. Analizar avance de un estudiante");
        System.out.println("9. Eliminar materia (y las que dependen de ella)");
        System.out.println("0. Salir");
    }

    // ------------------------------------------------------------- OPCIONES

    private static void cargarPlanEjemplo() {
        int plan = leerEntero("Plan 1 (Fundamentos de programación) o 2 (Proyecto Integrador I): ", 1, 2);
        arbol.vaciar();
        if (plan == 1) {
            arbol.insertarRaiz(new Materia("FPR", "Fundamentos de Programación", 1));
            arbol.insertar("FPR", new Materia("PES", "Programación Estructurada", 2), ArbolSeriacion.Lado.IZQUIERDO);
            arbol.insertar("FPR", new Materia("PYE", "Probabilidad y Estadística", 2), ArbolSeriacion.Lado.DERECHO);
            arbol.insertar("PES", new Materia("POO", "Programación Orientada a Objetos", 3), ArbolSeriacion.Lado.IZQUIERDO);
            arbol.insertar("PES", new Materia("PIN1", "Proyecto Integrador I", 3), ArbolSeriacion.Lado.DERECHO);
        } else {
            arbol.insertarRaiz(new Materia("PIN1", "Proyecto Integrador I", 3));
            arbol.insertar("PIN1", new Materia("POO", "Programación Orientada a Objetos", 3), ArbolSeriacion.Lado.IZQUIERDO);
            arbol.insertar("PIN1", new Materia("PIN2", "Proyecto Integrador II", 5), ArbolSeriacion.Lado.DERECHO);
            arbol.insertar("POO", new Materia("BDD", "Base de Datos", 3), ArbolSeriacion.Lado.IZQUIERDO);
            arbol.insertar("POO", new Materia("TCS", "Tópicos de Calidad para el Diseño de Software", 3), ArbolSeriacion.Lado.DERECHO);
            arbol.insertar("PIN2", new Materia("DAM", "Desarrollo de Aplicaciones Móviles", 4), ArbolSeriacion.Lado.IZQUIERDO);
            arbol.insertar("PIN2", new Materia("AWS", "Aplicaciones Web Orientadas a Servicios", 5), ArbolSeriacion.Lado.DERECHO);
            arbol.insertar("DAM", new Materia("AWB", "Aplicaciones Web", 4), ArbolSeriacion.Lado.IZQUIERDO);
            arbol.insertar("DAM", new Materia("ADS", "Análisis y Diseño de Software", 4), ArbolSeriacion.Lado.DERECHO);
            arbol.insertar("AWS", new Materia("BDA", "Bases de Datos Avanzadas", 5), ArbolSeriacion.Lado.IZQUIERDO);
            arbol.insertar("AWS", new Materia("EMS", "Estándares y Métricas para el Desarrollo de Software", 5), ArbolSeriacion.Lado.DERECHO);
        }
        System.out.println("Plan " + plan + " cargado: " + arbol.contarNodos() + " materias.");
    }

    private static void registrarRaiz() {
        arbol.insertarRaiz(leerMateria());
        System.out.println("Materia raíz registrada correctamente.");
    }

    private static void registrarSeriada() {
        String prerrequisito = leerTexto("Clave de la materia prerrequisito: ");
        Materia nueva = leerMateria();
        int lado = leerEntero("Posición (1 = izquierda, 2 = derecha): ", 1, 2);
        arbol.insertar(prerrequisito, nueva,
                lado == 1 ? ArbolSeriacion.Lado.IZQUIERDO : ArbolSeriacion.Lado.DERECHO);
        System.out.println("Materia " + nueva.getClave() + " registrada después de "
                + prerrequisito.trim().toUpperCase() + ".");
    }

    private static void buscarMateria() {
        String clave = leerTexto("Clave a buscar: ");
        Materia m = arbol.buscar(clave);
        System.out.println(m == null
                ? "No se encontró ninguna materia con la clave " + clave.trim().toUpperCase() + "."
                : "Encontrada -> " + m);
    }

    private static void mostrarRecorridos() {
        if (arbol.estaVacio()) {
            System.out.println("El árbol está vacío.");
            return;
        }
        imprimir("PREORDEN (raíz-izq-der)", arbol.preorden());
        imprimir("INORDEN (izq-raíz-der)", arbol.inorden());
        imprimir("POSTORDEN (izq-der-raíz)", arbol.postorden());
        System.out.println("POR NIVELES:");
        List<List<Materia>> niveles = arbol.porNiveles();
        for (int i = 0; i < niveles.size(); i++) {
            StringBuilder sb = new StringBuilder("  Nivel " + i + ": ");
            for (Materia m : niveles.get(i)) sb.append(m.getClave()).append(' ');
            System.out.println(sb.toString().stripTrailing());
        }
        System.out.println("Total de materias: " + arbol.contarNodos()
                + " | Altura: " + arbol.altura()
                + " | Materias terminales (hojas): " + arbol.contarHojas());
    }

    private static void mostrarRuta() {
        String clave = leerTexto("Clave de la materia: ");
        List<Materia> ruta = arbol.rutaPrerrequisitos(clave);
        System.out.println("Para cursar " + ruta.get(ruta.size() - 1).getNombre()
                + " se sigue la seriación:");
        for (int i = 0; i < ruta.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + ruta.get(i));
        }
    }

    private static void analizarAvance() {
        String nombre = leerTexto("Nombre del estudiante: ");
        String matricula = leerTexto("Matrícula: ");
        int cuatri = leerEntero("Cuatrimestre actual (1-10): ",
                Materia.CUATRIMESTRE_MIN, Materia.CUATRIMESTRE_MAX);
        Estudiante e = new Estudiante(nombre, matricula, cuatri);
        AnalizadorAvance.Reporte r = analizador.analizar(e);

        System.out.println();
        System.out.println("AVANCE DE " + e.getNombre().toUpperCase() + " (" + e.getMatricula()
                + ") - CUATRIMESTRE " + e.getCuatrimestreActual());
        System.out.print(analizador.arbolConEstados(e));
        System.out.println("[X] cursada   [>] en curso   [ ] por cursar");
        imprimir("MATERIAS CURSADAS (" + r.cursadas().size() + ")", r.cursadas());
        imprimir("MATERIAS EN CURSO (" + r.enCurso().size() + ")", r.enCurso());
        imprimir("MATERIAS POR CURSAR (" + r.porCursar().size() + ")", r.porCursar());
        System.out.printf("Avance en la seriación: %d de %d materias (%.1f%%)%n",
                r.cursadas().size(), r.total(), r.porcentajeAvance());
    }

    private static void eliminarMateria() {
        String clave = leerTexto("Clave de la materia a eliminar: ");
        int n = arbol.eliminar(clave);
        System.out.println("Se eliminaron " + n + " materia(s) de la seriación.");
    }

    // ------------------------------------------------------------- ENTRADA

    private static Materia leerMateria() {
        String clave = leerTexto("Clave: ");
        String nombre = leerTexto("Nombre: ");
        int cuatri = leerEntero("Cuatrimestre (1-10): ",
                Materia.CUATRIMESTRE_MIN, Materia.CUATRIMESTRE_MAX);
        return new Materia(clave, nombre, cuatri);
    }

    private static void imprimir(String titulo, List<Materia> materias) {
        System.out.println(titulo + ":");
        if (materias.isEmpty()) System.out.println("  (ninguna)");
        for (Materia m : materias) System.out.println("  " + m);
    }

    private static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = ENTRADA.nextLine();
            if (ECO) System.out.println(linea);
            if (!linea.isBlank()) return linea.trim();
            System.out.println("  El valor no puede estar vacío.");
        }
    }

    private static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= min && valor <= max) return valor;
                System.out.println("  Ingrese un número entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  '" + texto + "' no es un número válido.");
            }
        }
    }
}
