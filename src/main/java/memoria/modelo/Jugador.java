package memoria.modelo;


public class Jugador {

    public static final int LONGITUD_MAXIMA = 15;

    private final String nombre;
    private int pares;
    private int intentos;


    public Jugador(String nombre) {
        this.nombre = validarNombre(nombre);
    }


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
