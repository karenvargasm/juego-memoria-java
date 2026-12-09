package memoria;

import static memoria.EjecutarPruebas.prueba;
import static memoria.Verificar.igual;
import static memoria.Verificar.lanza;
import static memoria.Verificar.verdadero;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

import memoria.algoritmos.Barajado;
import memoria.algoritmos.BusquedaRecursiva;
import memoria.algoritmos.Combinaciones;
import memoria.algoritmos.Ordenamiento;
import memoria.estructuras.ListaEnlazada;

final class PruebasAlgoritmos {

    private PruebasAlgoritmos() {
    }

    /** Elemento con clave y etiqueta, para comprobar la estabilidad. */
    private static final class Par {
        private final int clave;
        private final int orden;

        private Par(int clave, int orden) {
            this.clave = clave;
            this.orden = orden;
        }
    }

    private static Integer[] aleatorio(Random r, int n, int rango) {
        Integer[] a = new Integer[n];
        for (int i = 0; i < n; i++) {
            a[i] = r.nextInt(rango);
        }
        return a;
    }

    static void ejecutar() {
        Comparator<Integer> natural = Comparator.naturalOrder();

        prueba("MergeSort: coincide con el orden de referencia en 200 arreglos aleatorios", () -> {
            Random r = new Random(1);
            for (int t = 0; t < 200; t++) {
                Integer[] a = aleatorio(r, r.nextInt(60), 20);
                Integer[] esperado = a.clone();
                Arrays.sort(esperado);
                Ordenamiento.mergeSort(a, natural);
                verdadero(Arrays.equals(esperado, a), "arreglo mal ordenado: " + Arrays.toString(a));
            }
        });
        prueba("MergeSort: es estable", () -> {
            Random r = new Random(2);
            Par[] pares = new Par[300];
            for (int i = 0; i < pares.length; i++) {
                pares[i] = new Par(r.nextInt(5), i);
            }
            Ordenamiento.mergeSort(pares, Comparator.comparingInt(p -> p.clave));
            for (int i = 1; i < pares.length; i++) {
                boolean ordenado = pares[i - 1].clave < pares[i].clave
                        || (pares[i - 1].clave == pares[i].clave && pares[i - 1].orden < pares[i].orden);
                verdadero(ordenado, "se perdió el orden relativo en la posición " + i);
            }
        });
        prueba("MergeSort: arreglo vacío y de un elemento", () -> {
            Integer[] vacio = {};
            Ordenamiento.mergeSort(vacio, natural);
            Integer[] uno = {5};
            Ordenamiento.mergeSort(uno, natural);
            igual(5, uno[0]);
        });
        prueba("QuickSort: coincide con el orden de referencia en 200 arreglos aleatorios", () -> {
            Random r = new Random(3);
            for (int t = 0; t < 200; t++) {
                Integer[] a = aleatorio(r, r.nextInt(80), 10);
                Integer[] esperado = a.clone();
                Arrays.sort(esperado);
                Ordenamiento.quickSort(a, natural);
                verdadero(Arrays.equals(esperado, a), "arreglo mal ordenado: " + Arrays.toString(a));
            }
        });
        prueba("QuickSort: arreglos ya ordenados, inversos e iguales", () -> {
            Integer[] asc = new Integer[500];
            Integer[] desc = new Integer[500];
            Integer[] iguales = new Integer[500];
            for (int i = 0; i < 500; i++) {
                asc[i] = i;
                desc[i] = 500 - i;
                iguales[i] = 7;
            }
            Ordenamiento.quickSort(asc, natural);
            Ordenamiento.quickSort(desc, natural);
            Ordenamiento.quickSort(iguales, natural);
            igual(0, asc[0]);
            igual(499, asc[499]);
            igual(1, desc[0]);
            igual(500, desc[499]);
            igual(7, iguales[250]);
        });
        prueba("QuickSort: ordena en orden descendente con comparador inverso", () -> {
            Integer[] a = {3, 9, 1, 7};
            Ordenamiento.quickSort(a, Comparator.reverseOrder());
            verdadero(Arrays.equals(new Integer[] {9, 7, 3, 1}, a), Arrays.toString(a));
        });

        prueba("Combinaciones: C(5,2) genera 10 combinaciones en orden lexicográfico", () -> {
            ListaEnlazada<int[]> c = Combinaciones.generar(5, 2);
            igual(10, c.tamano());
            igual("[0, 1]", Arrays.toString(c.obtener(0)));
            igual("[3, 4]", Arrays.toString(c.obtener(9)));
        });
        prueba("Combinaciones: la cantidad generada coincide con C(n,k) calculado", () -> {
            for (int n = 0; n <= 10; n++) {
                for (int k = 0; k <= n; k++) {
                    igual((long) Combinaciones.generar(n, k).tamano(), Combinaciones.contar(n, k));
                }
            }
            igual(18564L, Combinaciones.contar(18, 6));
            igual(43758L, Combinaciones.contar(18, 8));
        });
        prueba("Combinaciones: casos límite y argumentos inválidos", () -> {
            igual(1, Combinaciones.generar(4, 0).tamano());
            igual(1, Combinaciones.generar(4, 4).tamano());
            lanza(IllegalArgumentException.class, () -> Combinaciones.generar(3, 4));
            lanza(IllegalArgumentException.class, () -> Combinaciones.generar(3, -1));
        });
        prueba("Barajado: conserva los mismos elementos y es reproducible con la misma semilla", () -> {
            Integer[] a = new Integer[30];
            for (int i = 0; i < a.length; i++) {
                a[i] = i;
            }
            Integer[] b = a.clone();
            Barajado.barajar(a, new Random(9));
            Barajado.barajar(b, new Random(9));
            verdadero(Arrays.equals(a, b), "misma semilla debe dar misma permutación");
            Integer[] copia = a.clone();
            Arrays.sort(copia);
            for (int i = 0; i < copia.length; i++) {
                igual(i, copia[i]);
            }
            boolean cambio = false;
            for (int i = 0; i < a.length; i++) {
                cambio |= a[i] != i;
            }
            verdadero(cambio, "el arreglo debería haberse mezclado");
        });
        prueba("BusquedaRecursiva: encuentra la primera pareja", () -> {
            Integer[] a = {1, 2, 3, 2, 1};
            int[] r = BusquedaRecursiva.buscarPareja(a, (x, y) -> x.equals(y));
            igual("[0, 4]", Arrays.toString(r));
        });
        prueba("BusquedaRecursiva: sin pareja, vacío y un elemento devuelven null", () -> {
            verdadero(BusquedaRecursiva.buscarPareja(new Integer[] {1, 2, 3}, (x, y) -> x.equals(y)) == null, "sin pareja");
            verdadero(BusquedaRecursiva.buscarPareja(new Integer[] {}, (x, y) -> x.equals(y)) == null, "vacío");
            verdadero(BusquedaRecursiva.buscarPareja(new Integer[] {4}, (x, y) -> x.equals(y)) == null, "uno");
        });
    }
}
