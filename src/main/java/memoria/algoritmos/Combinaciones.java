package memoria.algoritmos;

import memoria.estructuras.ListaEnlazada;


public final class Combinaciones {

    private Combinaciones() {
    }


    public static ListaEnlazada<int[]> generar(int n, int k) {
        if (k < 0 || k > n) {
            throw new IllegalArgumentException("Se requiere 0 <= k <= n (n=" + n + ", k=" + k + ")");
        }
        ListaEnlazada<int[]> resultado = new ListaEnlazada<>();
        generar(0, n, k, new int[k], 0, resultado);
        return resultado;
    }


    private static void generar(int desde, int n, int k, int[] actual, int pos, ListaEnlazada<int[]> destino) {
        if (pos == k) {
            destino.agregar(actual.clone());
            return;
        }

        for (int valor = desde; valor <= n - (k - pos); valor++) {
            actual[pos] = valor;
            generar(valor + 1, n, k, actual, pos + 1, destino);
        }
    }


    public static long contar(int n, int k) {
        if (k < 0 || k > n) {
            throw new IllegalArgumentException("Se requiere 0 <= k <= n (n=" + n + ", k=" + k + ")");
        }
        if (k == 0) {
            return 1;
        }
        return contar(n, k - 1) * (n - k + 1) / k;
    }
}
