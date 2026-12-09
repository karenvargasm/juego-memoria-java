# Juego de Memoria — Proyecto Final de Estructuras de Datos

Aplicación de escritorio de memoria desarrollada en **Java 11+ y Swing** para la asignatura SIS-211. El objetivo es
encontrar todas las parejas antes de que se agote el tiempo. El proyecto aplica cinco estructuras de datos propias,
dos algoritmos de ordenamiento, recursividad y el patrón Modelo-Vista-Controlador (MVC).

## Funcionalidades

- **Tres niveles:** Fácil (3×4, 6 parejas, 90 s), Medio (4×4, 8 parejas, 120 s) y Difícil (4×6, 12 parejas, 180 s).
- **Uno o dos jugadores:** los turnos alternan al fallar; quien encuentra una pareja conserva el turno. En modo individual
  se solicita un solo nombre; en modo de dos jugadores aparecen los dos campos.
- **Pista:** revela durante aproximadamente 1,6 s una pareja que el jugador ya había visto. La pista suma un intento y
  no cambia el estado de las cartas en el modelo. Si aún no se conoce una pareja, el juego indica que hay que descubrir
  más cartas.
- **Interfaz Swing:** pantalla de bienvenida, paleta visual unificada, panel de estadísticas e historial, botones
  reutilizables y animación de giro horizontal de 260 ms en las cartas.
- **Ranking persistente:** se guarda en `datos/puntuaciones.csv`, separado por nivel y ordenado por tiempo y, en caso de
  empate, por intentos. Solo se conserva la mejor marca de cada jugador por nivel.
- **Atajos:** `Ctrl+N` para un juego nuevo, `Ctrl+H` para pedir una pista y `Ctrl+R` para abrir el ranking (la tecla de
  sistema equivalente se usa en macOS).
- **Sin dependencias externas:** las estructuras y algoritmos requeridos para el proyecto se implementaron en el código;
  Swing y Java2D forman parte del JDK.

## Requisitos

- JDK 11 o superior, con `java`, `javac` y `jar` disponibles en `PATH`.
- Windows, Linux o macOS con entorno gráfico para jugar.
- No se utiliza Maven, Gradle ni bibliotecas externas.

Comprueba el JDK desde una terminal:

```text
java -version
javac -version
```

## Compilar, ejecutar y probar

Abre una terminal en la carpeta raíz del repositorio.

### Windows

```bat
ejecutar.bat
compilar.bat
ejecutar_pruebas.bat
```

`ejecutar.bat` compila el proyecto automáticamente si todavía no existe `dist\MemoriaEstructuras.jar` y luego abre el
juego. También puedes hacer doble clic en el archivo. Los scripts cambian a la carpeta del proyecto antes de ejecutarse,
por lo que no es necesario modificar el código ni configurar un IDE.

### Linux y macOS

```bash
./ejecutar.sh
./compilar.sh
./ejecutar_pruebas.sh
```

Los scripts de compilación producen `dist/MemoriaEstructuras.jar`; los de ejecución lo inician con la codificación
UTF-8. Para lanzar el JAR manualmente:

```bash
java -Dfile.encoding=UTF-8 -jar dist/MemoriaEstructuras.jar
```

## Cómo jugar

1. Al iniciar se muestra la bienvenida. Pulsa **Comenzar partida** o **Nuevo juego**.
2. Elige el modo y el nivel. En modo individual escribe tu nombre en un único campo; en modo de dos jugadores completa
   los campos de ambos jugadores. Los nombres deben ser válidos y distintos.
3. Voltea dos cartas por intento. Si coinciden, quedan descubiertas y conservas el turno; si no, se ocultan después de
   una pausa y, en modo de dos jugadores, el turno pasa al oponente.
4. Usa **Pista** para consultar una pareja conocida. La ayuda cuesta un intento; el tiempo continúa avanzando.
5. Encuentra todas las parejas antes de que el reloj llegue a cero. En dos jugadores gana quien consigue más parejas.
6. El ranking registra victorias cuando la puntuación mejora la marca personal de ese jugador en el nivel.

## Capturas

Las imágenes se generan con la interfaz real y datos de ejemplo. La función Pista y el formulario de dos jugadores se
muestran en las siguientes capturas:

| Bienvenida | Configuración individual | Configuración de dos jugadores |
|---|---|---|
| ![Pantalla de bienvenida](docs/img/00_bienvenida.png) | ![Formulario con un campo para jugar solo](docs/img/01_nuevo_juego_individual.png) | ![Formulario con dos campos de jugadores](docs/img/01_nuevo_juego.png) |

| Partida en curso | Pista | Partida de dos jugadores |
|---|---|---|
| ![Partida en curso](docs/img/02_partida_en_curso.png) | ![Pista temporal](docs/img/03_pista.png) | ![Modo de dos jugadores](docs/img/04_dos_jugadores.png) |

| Partida ganada | Ranking |
|---|---|
| ![Partida ganada](docs/img/05_partida_ganada.png) | ![Ranking](docs/img/06_ranking.png) |

Para regenerar las capturas en Windows desde la raíz del proyecto:

```powershell
java.exe -cp "out\test" memoria.vista.CapturaPantallas "docs\img"
```

Si prefieres usar `debugjava` y PowerShell indica que bloqueó `debugjava.ps1`, permite scripts solo en la terminal actual
antes de ejecutarlo:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass -Force
```

Este ajuste temporal desaparece al cerrar esa sesión de PowerShell; no es necesario cambiar la política permanente del
sistema.

## Arquitectura

El programa separa las reglas del juego de la interfaz mediante MVC:

- **Modelo:** estado de partida, cartas, tablero, jugadores, puntuaciones y niveles.
- **Vista:** ventana Swing, tablero, animación de cartas, diálogos y elementos visuales reutilizables.
- **Controlador:** recibe acciones de la interfaz, actualiza el modelo y coordina los temporizadores.

```text
memoria
├── Main.java
├── controlador/     JuegoController
├── modelo/          PartidaMemoria, Tablero, Carta, Jugador, Puntuacion, Nivel, ...
├── vista/           VentanaPrincipal, PanelTablero, BotonCarta, diálogos, Tema, ...
├── estructuras/     Pila, ListaEnlazada, ColaCircular, ArbolBinarioBusqueda
├── algoritmos/      Ordenamiento, Combinaciones, Barajado, BusquedaRecursiva
└── persistencia/    RepositorioPuntuaciones, PersistenciaException
```

Diagramas: [arquitectura](docs/img/arquitectura.png), [clases MVC](docs/img/uml_mvc.png), [clases del modelo](docs/img/uml_modelo.png)
y [flujo de un turno](docs/img/flujo_turno.png). Los archivos fuente Graphviz están en [`docs/diagramas/`](docs/diagramas/).

## Estructuras de datos

Las implementaciones se encuentran en `memoria.estructuras`; la matriz es un arreglo bidimensional encapsulado en
`Tablero`.

| Estructura | Clase | Aplicación | Costo relevante |
|---|---|---|---|
| Matriz | `Carta[][]` en `Tablero` | Ubicar las cartas por fila y columna | Acceso O(1); espacio O(filas × columnas) |
| Pila | `Pila<T>` | Cartas seleccionadas durante el intento actual | `push`, `pop` y `peek`: O(1) |
| Lista enlazada | `ListaEnlazada<T>` | Historial, cartas vistas y resultados de recorridos | Agregar al final O(1); buscar o acceder por índice O(n) |
| Cola circular | `ColaCircular<T>` | Turnos de jugadores | Encolar, desencolar y rotar: O(1) |
| Árbol binario de búsqueda | `ArbolBinarioBusqueda<K,V>` | Mejor puntuación por jugador y por nivel | Búsqueda/inserción O(h); puede llegar a O(n) al no estar balanceado |

## Algoritmos y recursividad

| Algoritmo | Uso | Complejidad |
|---|---|---|
| MergeSort estable | Ordenar el ranking por tiempo, intentos y nombre | Tiempo O(n log n); espacio O(n) |
| QuickSort, pivote mediana de tres | Clasificar jugadores por parejas e intentos | Promedio O(n log n), peor O(n²); pila O(log n) por recursión sobre la partición menor |
| Generación de combinaciones (backtracking) | Seleccionar símbolos de la partida | O(C(n,k)·k), más el espacio del resultado |
| Fisher–Yates recursivo | Barajar las cartas | O(n) tiempo y O(n) pila |
| Búsqueda recursiva de pareja | Encontrar una pareja conocida para la pista | O(c²) tiempo y hasta O(c²) pila |
| Operaciones recursivas del ABB | Insertar, buscar, recorrido en orden y altura | O(h) para buscar/insertar; O(n) para recorrer |

En QuickSort se recurre únicamente sobre la partición más pequeña y se procesa la otra iterativamente para limitar el
uso de la pila. El ABB no se autoequilibra; la pantalla de ranking muestra su altura para hacer visible esa propiedad.

## Pruebas y manejo de errores

En Windows, `ejecutar_pruebas.bat`; en Linux/macOS, `./ejecutar_pruebas.sh`. El ejecutor propio informa **52 pruebas
automáticas** de estructuras, algoritmos, reglas, persistencia y entradas inválidas. También existe una prueba de humo
del controlador con temporizadores reales (`memoria.vista.PruebaHumoControlador`), además de la utilidad
`memoria.vista.CapturaPantallas` para generar las imágenes de documentación.

La aplicación valida nombres y movimientos, y presenta errores de persistencia sin ocultarlos. Las filas dañadas del CSV
se ignoran durante la carga y se contabilizan; los errores de lectura o escritura se notifican al usuario.

## Informe y documentos

- Informe final: [PDF](Informe_Juego_de_Memoria.pdf).
- Fuente editable del informe: [`docs/informe/informe.html`](docs/informe/informe.html).
- Diagramas en formato fuente: [`docs/diagramas/`](docs/diagramas/).

## Estructura del repositorio

```text
.
├── src/main/java/memoria/       Código de producción
├── src/test/java/memoria/       Pruebas y generador de capturas
├── docs/img/                    Capturas y diagramas PNG
├── docs/diagramas/              Diagramas Graphviz (.dot)
├── docs/informe/                Fuente HTML del informe
├── datos/                       Puntuaciones (se crea al guardar una marca)
├── dist/                        JAR generado al compilar
├── compilar.*                   Scripts de compilación
├── ejecutar.*                   Scripts de ejecución
└── ejecutar_pruebas.*           Scripts de pruebas
```
