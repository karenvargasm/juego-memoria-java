package memoria.algoritmos;

import java.util.function.BiPredicate;

/**
 * Búsqueda recursiva de parejas dentro de un arreglo.
 *
 * <p><b>Uso en el juego:</b> la función "Pista" busca, entre las cartas que
 * los jugadores ya han visto, dos que formen pareja.</p>
 */
public final class BusquedaRecursiva {

    private BusquedaRecursiva() {
    }

    /**
     * Busca el primer par de posiciones (i, j), con i &lt; j, cuyos elementos
     * cumplen el predicado.
     *
     * <p>Tiempo O(n²) en el peor caso; pila de recursión O(n²) en el peor caso
     * (una llamada por par de índices examinado), aceptable porque n &le; 24
     * cartas en el juego.</p>
     *
     * @return {@code {i, j}} o {@code null} si no existe ninguna pareja
     */
    public static <T> int[] buscarPareja(T[] datos, BiPredicate<? super T, ? super T> sonPareja) {
        return buscar(datos, 0, 1, sonPareja);
    }

    private static <T> int[] buscar(T[] datos, int i, int j, BiPredicate<? super T, ? super T> sonPareja) {
        if (i >= datos.length - 1) {
            return null; // caso base 1: no quedan pares de índices por revisar
        }
        if (j >= datos.length) {
            return buscar(datos, i + 1, i + 2, sonPareja); // pasar al siguiente i
        }
        if (sonPareja.test(datos[i], datos[j])) {
            return new int[] {i, j}; // caso base 2: pareja encontrada
        }
        return buscar(datos, i, j + 1, sonPareja); // caso recursivo
    }
}
