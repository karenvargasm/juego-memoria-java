package memoria.modelo;

/**
 * Catálogo de símbolos de las cartas. Hay 6 formas × 3 colores = 18 símbolos
 * distintos, identificados por un entero de 0 a 17. El modelo sólo conoce el
 * identificador y el nombre; el dibujo corresponde a la vista.
 */
public final class Simbolo {

    public static final String[] FORMAS = {"Círculo", "Cuadrado", "Triángulo", "Rombo", "Estrella", "Corazón"};
    public static final String[] COLORES = {"naranja", "azul", "morado"};
    /** Total de símbolos disponibles (formas × colores). */
    public static final int TOTAL = FORMAS.length * COLORES.length;

    private Simbolo() {
    }

    public static int forma(int id) {
        validar(id);
        return id % FORMAS.length;
    }

    public static int color(int id) {
        validar(id);
        return id / FORMAS.length;
    }

    public static String nombre(int id) {
        validar(id);
        return FORMAS[forma(id)] + " " + COLORES[color(id)];
    }

    private static void validar(int id) {
        if (id < 0 || id >= TOTAL) {
            throw new IllegalArgumentException("Símbolo inexistente: " + id);
        }
    }
}
