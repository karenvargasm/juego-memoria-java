package memoria.modelo;

import java.util.Random;

import memoria.algoritmos.Barajado;
import memoria.algoritmos.Combinaciones;
import memoria.estructuras.ListaEnlazada;

/**
 * Tablero del juego: una <b>matriz bidimensional</b> de cartas.
 */
public class Tablero {

    private final Carta[][] cartas;

    private Tablero(Carta[][] cartas) {
        this.cartas = cartas;
    }

    /**
     * Genera un tablero aleatorio para el nivel indicado:
     * <ol>
     *   <li>genera recursivamente todas las combinaciones de {@code pares}
     *       símbolos y elige una al azar;</li>
     *   <li>duplica cada símbolo (cada uno forma una pareja);</li>
     *   <li>baraja recursivamente (Fisher-Yates) y rellena la matriz.</li>
     * </ol>
     */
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

    /** Construye un tablero con un orden de símbolos dado (útil en pruebas). */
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

    /**
     * @throws IllegalArgumentException si la posición está fuera del tablero
     */
    public Carta obtener(int fila, int columna) {
        if (fila < 0 || fila >= filas() || columna < 0 || columna >= columnas()) {
            throw new IllegalArgumentException("Posición fuera del tablero: (" + fila + ", " + columna + ")");
        }
        return cartas[fila][columna];
    }
}
