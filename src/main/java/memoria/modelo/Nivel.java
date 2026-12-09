package memoria.modelo;

/**
 * Niveles de dificultad. Cada nivel define el tamaño de la matriz de cartas
 * y el tiempo límite de la partida.
 */
public enum Nivel {
    FACIL("Fácil", 3, 4, 90),
    MEDIO("Medio", 4, 4, 120),
    DIFICIL("Difícil", 4, 6, 180);

    private final String etiqueta;
    private final int filas;
    private final int columnas;
    private final int segundosLimite;

    Nivel(String etiqueta, int filas, int columnas, int segundosLimite) {
        this.etiqueta = etiqueta;
        this.filas = filas;
        this.columnas = columnas;
        this.segundosLimite = segundosLimite;
    }

    public int filas() {
        return filas;
    }

    public int columnas() {
        return columnas;
    }

    public int segundosLimite() {
        return segundosLimite;
    }

    /** Cantidad de parejas = cartas / 2. */
    public int pares() {
        return filas * columnas / 2;
    }

    public String etiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta + " (" + filas + "×" + columnas + ", " + segundosLimite + " s)";
    }
}
