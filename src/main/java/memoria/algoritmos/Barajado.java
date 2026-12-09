package memoria.algoritmos;

import java.util.Random;

/**
 * Barajado de Fisher-Yates en versión recursiva.
 *
 * <p>Produce cada permutación con la misma probabilidad (si el generador
 * aleatorio es uniforme). Tiempo O(n); pila de recursión O(n).</p>
 */
public final class Barajado {

    private Barajado() {
    }

    /** Baraja el arreglo completo. */
    public static <T> void barajar(T[] datos, Random azar) {
        barajar(datos, datos.length - 1, azar);
    }

    /**
     * Caso base: {@code ultimo <= 0} (queda un solo elemento, ya está en su
     * lugar). Caso recursivo: intercambiar la posición {@code ultimo} con una
     * posición aleatoria {@code j <= ultimo} y barajar el resto.
     */
    private static <T> void barajar(T[] datos, int ultimo, Random azar) {
        if (ultimo <= 0) {
            return;
        }
        int j = azar.nextInt(ultimo + 1);
        T tmp = datos[ultimo];
        datos[ultimo] = datos[j];
        datos[j] = tmp;
        barajar(datos, ultimo - 1, azar);
    }
}
