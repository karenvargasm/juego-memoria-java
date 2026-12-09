package memoria.modelo;

/** Jugador de una partida: nombre, parejas encontradas e intentos realizados. */
public class Jugador {

    public static final int LONGITUD_MAXIMA = 15;

    private final String nombre;
    private int pares;
    private int intentos;

    /**
     * @throws IllegalArgumentException si el nombre no es válido (ver {@link #validarNombre})
     */
    public Jugador(String nombre) {
        this.nombre = validarNombre(nombre);
    }

    /**
     * Valida un nombre: no vacío, hasta {@value #LONGITUD_MAXIMA} caracteres y
     * sin punto y coma (se usa como separador en el archivo de puntuaciones).
     *
     * @return el nombre sin espacios sobrantes
     * @throws IllegalArgumentException si no cumple las reglas
     */
    public static String validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        String limpio = nombre.trim();
        if (limpio.length() > LONGITUD_MAXIMA) {
            throw new IllegalArgumentException("El nombre admite como máximo " + LONGITUD_MAXIMA + " caracteres");
        }
        if (limpio.indexOf(';') >= 0 || limpio.indexOf('\n') >= 0 || limpio.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("El nombre no puede contener ';' ni saltos de línea");
        }
        return limpio;
    }

    public String nombre() {
        return nombre;
    }

    public int pares() {
        return pares;
    }

    public int intentos() {
        return intentos;
    }

    void sumarPar() {
        pares++;
    }

    void registrarIntento() {
        intentos++;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
