package memoria.algoritmos;

import java.util.Comparator;

/**
 * Algoritmos de ordenamiento implementados desde cero (sin usar
 * {@code Arrays.sort} ni {@code Collections.sort}).
 *
 * <ul>
 *   <li>{@link #mergeSort}: ordenamiento por mezcla. Estable, O(n log n) en
 *       todos los casos. Se usa para el <b>ranking</b>, donde la estabilidad
 *       conserva el orden de inserción en caso de empates.</li>
 *   <li>{@link #quickSort}: ordenamiento rápido con pivote mediana de tres.
 *       O(n log n) promedio, O(n²) en el peor caso, in-place. Se usa para
 *       la <b>clasificación de jugadores</b> de una partida (arreglos muy
 *       pequeños).</li>
 * </ul>
 */
public final class Ordenamiento {

    private Ordenamiento() {
    }

    // ------------------------------------------------------------------
    // MergeSort
    // ------------------------------------------------------------------

    /**
     * Ordena el arreglo de forma estable con MergeSort.
     * Tiempo O(n log n); espacio auxiliar O(n); pila de recursión O(log n).
     *
     * @param datos arreglo a ordenar (se modifica)
     * @param cmp   criterio de orden
     */
    public static <T> void mergeSort(T[] datos, Comparator<? super T> cmp) {
        if (datos.length < 2) {
            return;
        }
        T[] auxiliar = datos.clone();
        mergeSort(datos, auxiliar, 0, datos.length - 1, cmp);
    }

    /** Caso base: segmento de 0 o 1 elemento. Caso recursivo: dividir y mezclar. */
    private static <T> void mergeSort(T[] a, T[] aux, int inicio, int fin, Comparator<? super T> cmp) {
        if (inicio >= fin) {
            return;
        }
        int medio = (inicio + fin) >>> 1;
        mergeSort(a, aux, inicio, medio, cmp);
        mergeSort(a, aux, medio + 1, fin, cmp);
        mezclar(a, aux, inicio, medio, fin, cmp);
    }

    private static <T> void mezclar(T[] a, T[] aux, int inicio, int medio, int fin, Comparator<? super T> cmp) {
        System.arraycopy(a, inicio, aux, inicio, fin - inicio + 1);
        int i = inicio;
        int j = medio + 1;
        for (int k = inicio; k <= fin; k++) {
            if (i > medio) {
                a[k] = aux[j++];
            } else if (j > fin) {
                a[k] = aux[i++];
            } else if (cmp.compare(aux[j], aux[i]) < 0) {
                a[k] = aux[j++]; // estrictamente menor: conserva la estabilidad
            } else {
                a[k] = aux[i++];
            }
        }
    }

    // ------------------------------------------------------------------
    // QuickSort
    // ------------------------------------------------------------------

    /**
     * Ordena el arreglo con QuickSort (no estable).
     * Tiempo O(n log n) promedio y O(n²) en el peor caso; espacio O(log n)
     * porque siempre se recurre sobre la partición más pequeña.
     */
    public static <T> void quickSort(T[] datos, Comparator<? super T> cmp) {
        quickSort(datos, 0, datos.length - 1, cmp);
    }

    private static <T> void quickSort(T[] a, int inicio, int fin, Comparator<? super T> cmp) {
        while (inicio < fin) { // caso base: segmento vacío o de un elemento
            int p = particionar(a, inicio, fin, cmp);
            // Recursión sobre el lado menor; el mayor se resuelve iterando.
            if (p - inicio < fin - p) {
                quickSort(a, inicio, p - 1, cmp);
                inicio = p + 1;
            } else {
                quickSort(a, p + 1, fin, cmp);
                fin = p - 1;
            }
        }
    }

    /** Partición de Lomuto con pivote mediana de tres. Devuelve la posición final del pivote. */
    private static <T> int particionar(T[] a, int inicio, int fin, Comparator<? super T> cmp) {
        int medio = (inicio + fin) >>> 1;
        if (cmp.compare(a[medio], a[inicio]) < 0) {
            intercambiar(a, medio, inicio);
        }
        if (cmp.compare(a[fin], a[inicio]) < 0) {
            intercambiar(a, fin, inicio);
        }
        if (cmp.compare(a[fin], a[medio]) < 0) {
            intercambiar(a, fin, medio);
        }
        intercambiar(a, medio, fin); // el pivote (mediana) queda al final
        T pivote = a[fin];
        int frontera = inicio;
        for (int i = inicio; i < fin; i++) {
            if (cmp.compare(a[i], pivote) < 0) {
                intercambiar(a, i, frontera++);
            }
        }
        intercambiar(a, frontera, fin);
        return frontera;
    }

    private static <T> void intercambiar(T[] a, int i, int j) {
        T tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }
}
