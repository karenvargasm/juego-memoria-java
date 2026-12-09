package memoria.algoritmos;

import java.util.function.BiPredicate;


public final class BusquedaRecursiva {

    private BusquedaRecursiva() {
    }

    public static <T> int[] buscarPareja(T[] datos, BiPredicate<? super T, ? super T> sonPareja) {
        return buscar(datos, 0, 1, sonPareja);
    }

    private static <T> int[] buscar(T[] datos, int i, int j, BiPredicate<? super T, ? super T> sonPareja) {
        if (i >= datos.length - 1) {
            return null;
        }
        if (j >= datos.length) {
            return buscar(datos, i + 1, i + 2, sonPareja);
        }
        if (sonPareja.test(datos[i], datos[j])) {
            return new int[] {i, j};
        }
        return buscar(datos, i, j + 1, sonPareja);
    }
}
