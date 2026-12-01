# Seriación de materias con Árbol Binario (U3 – Caso práctico #1)

**Asignatura:** Estructuras de Datos · **Unidad:** Estructuras de datos avanzadas
**Alumnos:** Agdiel Saldaña Capetillo (253582) · Brandon Ryan Damas López (253555)
**Repositorio:** https://github.com/agdisc11/253582_253555_U3_CP

## Problema

El plan de estudios de la Ingeniería en Tecnologías de la Información e Innovación Digital
establece la seriación de materias: una materia prerrequisito abre el camino a materias
posteriores. Cada materia tiene **clave, nombre y cuatrimestre**. Dado el cuatrimestre actual
de un estudiante, el programa determina qué materias **ya cursó**, cuáles **está cursando** y
cuáles **le faltan por cursar**.

## Solución

Se implementa un **árbol binario artesanal** (nodos enlazados, sin usar `TreeMap`):

| Concepto del árbol | Significado en el caso |
|---|---|
| Raíz | Materia que abre la seriación |
| Nodo | Una materia (clave, nombre, cuatrimestre) |
| Hijo izquierdo / derecho | Materias que se abren al acreditar la materia padre (máx. 2) |
| Hoja | Materia terminal: no abre otras materias |
| Camino raíz → nodo | Cadena de prerrequisitos de una materia |
| Altura | Número de niveles de la seriación |

### Clases

| Clase | Rol |
|---|---|
| `Materia` | Entidad: clave, nombre y cuatrimestre (con validaciones) |
| `Estudiante` | Entidad: nombre, matrícula y cuatrimestre actual |
| `Nodo` | Nodo del árbol: materia + hijo izquierdo + hijo derecho |
| `ArbolSeriacion` | Árbol binario: insertar, buscar, recorridos, ruta, eliminar, altura, hojas, dibujar |
| `AnalizadorAvance` | Proceso: clasifica las materias según el cuatrimestre del estudiante |
| `Main` | Menú de consola |

## Compilar y ejecutar

Requiere JDK 17 o superior.

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

Para reproducir una ejecución con la entrada redirigida desde un archivo (y ver lo que se
teclea), se usa el modo eco:

```bash
java -Deco=true -cp out Main < pruebas/exito.txt
java -Deco=true -cp out Main < pruebas/fallo.txt
```

## Menú

```
1. Cargar plan de estudios de ejemplo
2. Registrar materia raíz
3. Registrar materia seriada (hija de un prerrequisito)
4. Buscar materia por clave
5. Mostrar recorridos y estadísticas del árbol
6. Mostrar árbol de seriación
7. Consultar ruta de prerrequisitos de una materia
8. Analizar avance de un estudiante
9. Eliminar materia (y las que dependen de ella)
0. Salir
```

## Casos de fallo controlados

- Opción de menú fuera de rango o texto en lugar de número.
- Cuatrimestre fuera del rango 1–10.
- Registrar una segunda raíz.
- Registrar una materia cuyo prerrequisito no existe.
- Clave de materia duplicada.
- Posición (izquierda/derecha) ya ocupada.
- Buscar, consultar ruta o eliminar una clave inexistente.
- Analizar avance o mostrar recorridos con el árbol vacío.

## Diagramas

- `docs/diagrama_casos_uso.png`
- `docs/diagrama_clases.png`
