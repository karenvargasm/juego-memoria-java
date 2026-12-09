package memoria.algoritmos;

import java.util.Comparator;


public final class Ordenamiento {

    private Ordenamiento() {
    }



    public static <T> void mergeSort(T[] datos, Comparator<? super T> cmp) {
        if (datos.length < 2) {
            return;
        }
        T[] auxiliar = datos.clone();
        mergeSort(datos, auxiliar, 0, datos.length - 1, cmp);
    }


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
                a[k] = aux[j++];
            } else {
                a[k] = aux[i++];
            }
        }
    }





    public static <T> void quickSort(T[] datos, Comparator<? super T> cmp) {
        quickSort(datos, 0, datos.length - 1, cmp);
    }

    private static <T> void quickSort(T[] a, int inicio, int fin, Comparator<? super T> cmp) {
        while (inicio < fin) {
            int p = particionar(a, inicio, fin, cmp);

            if (p - inicio < fin - p) {
                quickSort(a, inicio, p - 1, cmp);
                inicio = p + 1;
            } else {
                quickSort(a, p + 1, fin, cmp);
                fin = p - 1;
            }
        }
    }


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
        intercambiar(a, medio, fin);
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
