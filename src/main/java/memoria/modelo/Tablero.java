package memoria.modelo;

import java.util.Random;

import memoria.algoritmos.Barajado;
import memoria.algoritmos.Combinaciones;
import memoria.estructuras.ListaEnlazada;


public class Tablero {

    private final Carta[][] cartas;

    private Tablero(Carta[][] cartas) {
        this.cartas = cartas;
    }


    public static Tablero generar(Nivel nivel, Random azar) {
        int pares = nivel.pares();
        ListaEnlazada<int[]> combinaciones = Combinaciones.generar(Simbolo.TOTAL, pares);
        int[] elegidos = combinaciones.obtener(azar.nextInt(combinaciones.tamano()));

        Integer[] mazo = new Integer[pares * 2];
        for (int i = 0; i < pares; i++) {
            mazo[2 * i] = elegidos[i];
            mazo[2 * i + 1] = elegidos[i];
        }
        Barajado.barajar(mazo, azar);

        return desdeMazo(nivel.filas(), nivel.columnas(), mazo);
    }


    public static Tablero desdeMazo(int filas, int columnas, Integer[] simbolos) {
        if (filas <= 0 || columnas <= 0 || simbolos.length != filas * columnas || simbolos.length % 2 != 0) {
            throw new IllegalArgumentException("Dimensiones o mazo inválidos");
        }
        Carta[][] matriz = new Carta[filas][columnas];
        for (int k = 0; k < simbolos.length; k++) {
            matriz[k / columnas][k % columnas] = new Carta(simbolos[k], k / columnas, k % columnas);
        }
        return new Tablero(matriz);
    }

    public int filas() {
        return cartas.length;
    }

    public int columnas() {
        return cartas[0].length;
    }


    public Carta obtener(int fila, int columna) {
        if (fila < 0 || fila >= filas() || columna < 0 || columna >= columnas()) {
            throw new IllegalArgumentException("Posición fuera del tablero: (" + fila + ", " + columna + ")");
        }
        return cartas[fila][columna];
    }
}
