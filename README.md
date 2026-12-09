# Juego de Memoria — Proyecto Final de Estructuras de Datos (SIS-211)

Juego de memoria (*Memory Game*) en **Java 11+ con Swing**. El jugador debe encontrar todas las parejas de cartas
iguales antes de que se agote el tiempo. El proyecto está pensado para demostrar el uso correcto de estructuras de
datos, ordenamiento y recursividad; **todas las estructuras y algoritmos están implementados desde cero** (no se usan
`Stack`, `LinkedList`, `TreeMap`, `Arrays.sort`, etc. en el código del juego).

![Partida en curso](docs/img/02_partida_en_curso.png)

## Características

- 3 niveles: **Fácil** (3×4, 90 s), **Medio** (4×4, 120 s) y **Difícil** (4×6, 180 s), con **tiempo limitado**.
- **Contador de intentos** y de parejas encontradas, historial de movimientos en pantalla.
- Modo **1 jugador** o **2 jugadores** (turnos alternados; quien acierta conserva el turno).
- Botón **Pista**: resalta una pareja que ya se ha visto (cuesta un intento).
- **Ranking de puntuaciones** por nivel (menor tiempo y, a igualdad, menos intentos), guardado en `datos/puntuaciones.csv`.
- Manejo de errores: nombres inválidos, movimientos no permitidos, archivo de puntuaciones dañado o no escribible.

## Requisitos

| Dependencia | Versión |
|-------------|---------|
| JDK (javac, jar, java) | 11 o superior (probado con 21) |
| Librerías externas | **Ninguna** |

## Cómo compilar y ejecutar

**Linux / macOS**

```bash
./compilar.sh      # genera dist/MemoriaEstructuras.jar
./ejecutar.sh      # compila si hace falta y abre el juego
./ejecutar_pruebas.sh   # compila y ejecuta las pruebas automáticas
```

**Windows**

```bat
compilar.bat
ejecutar.bat
ejecutar_pruebas.bat
```

**Sin scripts** (cualquier sistema):

```bash
mkdir -p out && javac --release 11 -encoding UTF-8 -d out $(find src/main -name '*.java')
java -cp out memoria.Main
```

También se puede abrir la carpeta en IntelliJ IDEA, NetBeans o Eclipse como proyecto Java con `src/main/java` como
carpeta de fuentes y `src/test/java` como carpeta de pruebas.

## Ejemplos de uso

1. Al abrir el juego aparece el diálogo **Nuevo juego**: elige 1 o 2 jugadores, escribe los nombres y el nivel.
2. Pulsa dos cartas por turno. Si coinciden quedan descubiertas (verde) y sigues jugando; si no, se ocultan y pasa
   el turno.
3. Usa **Pista** (Ctrl+H) para ver una pareja ya vista, **Ranking** (Ctrl+R) para consultar las mejores marcas y
   **Nuevo juego** (Ctrl+N) para reiniciar.
4. Al ganar, tu tiempo e intentos se guardan en el ranking si mejoran tu marca anterior en ese nivel.

| Nuevo juego | Dos jugadores | Pista | Ranking |
|---|---|---|---|
| ![](docs/img/01_nuevo_juego.png) | ![](docs/img/04_dos_jugadores.png) | ![](docs/img/03_pista.png) | ![](docs/img/06_ranking.png) |

## Estructuras de datos utilizadas (todas propias)

| Estructura | Clase | Dónde se usa | Por qué |
|---|---|---|---|
| **Matriz** (arreglo 2D) | `Tablero` (`Carta[][]`) | Distribución de las cartas | Acceso directo O(1) por fila y columna |
| **Pila** | `Pila<T>` | Cartas seleccionadas temporalmente (máx. 2) | Se apilan al voltear y se desapilan al evaluar el intento (LIFO) |
| **Lista enlazada** | `ListaEnlazada<T>` | Historial de movimientos y cartas ya vistas | Inserción al final O(1) sin tamaño fijo |
| **Cola circular** | `ColaCircular<T>` | Turnos de los jugadores | `rotar()` pasa el turno en O(1) sin mover elementos |
| **Árbol binario de búsqueda** | `ArbolBinarioBusqueda<K,V>` | Puntuaciones por jugador (un árbol por nivel) | Buscar/actualizar el récord de un jugador en O(h) |

## Algoritmos

| Tipo | Algoritmo | Clase | Uso | Tiempo | Espacio |
|---|---|---|---|---|---|
| Ordenamiento | **MergeSort** (estable) | `Ordenamiento.mergeSort` | Ranking por tiempo e intentos | O(n log n) | O(n) |
| Ordenamiento | **QuickSort** (mediana de 3) | `Ordenamiento.quickSort` | Clasificación de jugadores por parejas | O(n log n) prom. / O(n²) peor | O(log n) |
| Recursividad | Generación de combinaciones (backtracking) | `Combinaciones.generar` | Elegir qué símbolos usa cada partida | O(C(n,k)·k) | O(C(n,k)·k) |
| Recursividad | Fisher-Yates recursivo | `Barajado.barajar` | Barajar las cartas | O(n) | O(n) |
| Recursividad | Búsqueda recursiva de parejas | `BusquedaRecursiva.buscarPareja` | Botón «Pista» | O(n²) | O(n²) pila |
| Recursividad | Inserción, búsqueda, recorrido en orden y altura del ABB | `ArbolBinarioBusqueda` | Ranking | O(h) / O(n) | O(h) |

## Arquitectura

Patrón **MVC** con paquetes separados por responsabilidad (`src/main/java/memoria/`):

```
memoria
├── Main.java                  Punto de entrada
├── controlador/               JuegoController (eventos y temporizadores)
├── modelo/                    PartidaMemoria, Tablero, Carta, Jugador, Movimiento, Puntuacion, Nivel, ...
├── vista/                     VentanaPrincipal, PanelTablero, BotonCarta, diálogos (Swing)
├── estructuras/               Pila, ListaEnlazada, ColaCircular, ArbolBinarioBusqueda
├── algoritmos/                Ordenamiento, Combinaciones, Barajado, BusquedaRecursiva
└── persistencia/              RepositorioPuntuaciones (CSV)
```

![Arquitectura](docs/img/arquitectura.png)

Más diagramas: [diagrama de clases del modelo](docs/img/uml_modelo.png), [diagrama de clases MVC](docs/img/uml_mvc.png)
y [flujo de un turno](docs/img/flujo_turno.png). Los fuentes `.dot` (Graphviz) están en `docs/diagramas/`.

## Pruebas

`./ejecutar_pruebas.sh` ejecuta **52 pruebas automáticas** sin librerías externas (estructuras, algoritmos, reglas del
juego, persistencia y manejo de errores). Además hay una prueba de humo de la interfaz con temporizadores reales
(`xvfb-run -a java -cp out/test memoria.vista.PruebaHumoControlador` en Linux sin pantalla) y la herramienta
`memoria.vista.CapturaPantallas` que generó las capturas de `docs/img/`.

## Informe

El informe del proyecto está en [`Informe_Juego_de_Memoria.pdf`](Informe_Juego_de_Memoria.pdf) (su fuente editable es `docs/informe/informe.html`).

## Estructura del repositorio

```
.
├── src/main/java/memoria/...   Código fuente (por paquetes)
├── src/test/java/memoria/...   Pruebas
├── docs/img/                   Capturas y diagramas (PNG)
├── docs/diagramas/             Fuentes Graphviz (.dot)
├── docs/informe/               Fuente HTML del informe
├── datos/                      Archivo de puntuaciones (se crea al ganar)
├── Informe_Juego_de_Memoria.pdf Informe final
└── compilar|ejecutar|ejecutar_pruebas (.sh / .bat)
```
