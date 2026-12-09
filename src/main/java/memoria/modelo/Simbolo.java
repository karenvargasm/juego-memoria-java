package memoria.modelo;


public final class Simbolo {

    public static final String[] FORMAS = {"Círculo", "Cuadrado", "Triángulo", "Rombo", "Estrella", "Corazón"};
    public static final String[] COLORES = {"naranja", "azul", "morado"};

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
