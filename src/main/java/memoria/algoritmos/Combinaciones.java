package memoria.algoritmos;

import memoria.estructuras.ListaEnlazada;

/**
 * Generación recursiva (backtracking) de combinaciones sin repetición.
 *
 * <p><b>Uso en el juego:</b> cada partida usa un subconjunto distinto de
 * símbolos. Se generan todas las combinaciones de {@code k} símbolos tomados
 * de un total de {@code n} y se elige una al azar, de modo que cada nivel
 * muestre un conjunto de cartas diferente.</p>
 */
public final class Combinaciones {

    private Combinaciones() {
    }

    /**
     * Genera todas las combinaciones de {@code k} elementos del conjunto
     * {0, 1, ..., n-1}, en orden lexicográfico.
     *
     * <p>Tiempo O(C(n,k) · k); espacio O(C(n,k) · k) para el resultado y
     * O(k) de pila de recursión.</p>
     *
     * @throws IllegalArgumentException si {@code k < 0} o {@code k > n}
     */
    public static ListaEnlazada<int[]> generar(int n, int k) {
        if (k < 0 || k > n) {
            throw new IllegalArgumentException("Se requiere 0 <= k <= n (n=" + n + ", k=" + k + ")");
        }
        ListaEnlazada<int[]> resultado = new ListaEnlazada<>();
        generar(0, n, k, new int[k], 0, resultado);
        return resultado;
    }

    /**
     * @param desde primer valor permitido en la posición actual
     * @param pos   cuántos elementos lleva elegidos la combinación parcial
     */
    private static void generar(int desde, int n, int k, int[] actual, int pos, ListaEnlazada<int[]> destino) {
        if (pos == k) { // caso base: combinación completa
            destino.agregar(actual.clone());
            return;
        }
        // poda: deben quedar suficientes valores para completar la combinación
        for (int valor = desde; valor <= n - (k - pos); valor++) {
            actual[pos] = valor;
            generar(valor + 1, n, k, actual, pos + 1, destino); // caso recursivo
        }
    }

    /**
     * Calcula C(n, k) de forma recursiva con la relación
     * C(n,k) = C(n,k-1) · (n-k+1) / k, con C(n,0) = 1.
     * Se usa para verificar la cantidad de combinaciones generadas.
     * Tiempo O(k); pila O(k).
     */
    public static long contar(int n, int k) {
        if (k < 0 || k > n) {
            throw new IllegalArgumentException("Se requiere 0 <= k <= n (n=" + n + ", k=" + k + ")");
        }
        if (k == 0) {
            return 1; // caso base
        }
        return contar(n, k - 1) * (n - k + 1) / k;
    }
}
