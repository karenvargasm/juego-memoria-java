package memoria.modelo;

import java.time.LocalDate;
import java.util.Comparator;


public class Puntuacion {


    public static final Comparator<Puntuacion> ORDEN_RANKING = new Comparator<Puntuacion>() {
        @Override
        public int compare(Puntuacion a, Puntuacion b) {
            if (a.segundos != b.segundos) {
                return Integer.compare(a.segundos, b.segundos);
            }
            if (a.intentos != b.intentos) {
                return Integer.compare(a.intentos, b.intentos);
            }
            return a.jugador.compareToIgnoreCase(b.jugador);
        }
    };

    private final String jugador;
    private final Nivel nivel;
    private final int segundos;
    private final int intentos;
    private final LocalDate fecha;

    public Puntuacion(String jugador, Nivel nivel, int segundos, int intentos, LocalDate fecha) {
        this.jugador = Jugador.validarNombre(jugador);
        if (nivel == null || fecha == null) {
            throw new IllegalArgumentException("Nivel y fecha son obligatorios");
        }
        if (segundos < 0 || intentos < 0) {
            throw new IllegalArgumentException("Tiempo e intentos no pueden ser negativos");
        }
        this.nivel = nivel;
        this.segundos = segundos;
        this.intentos = intentos;
        this.fecha = fecha;
    }

    public String jugador() {
        return jugador;
    }

    public Nivel nivel() {
        return nivel;
    }

    public int segundos() {
        return segundos;
    }

    public int intentos() {
        return intentos;
    }

    public LocalDate fecha() {
        return fecha;
    }


    public boolean mejorQue(Puntuacion otra) {
        return ORDEN_RANKING.compare(this, otra) < 0;
    }


    public static String formatearTiempo(int segundos) {
        return String.format("%02d:%02d", segundos / 60, segundos % 60);
    }

    @Override
    public String toString() {
        return jugador + " - " + formatearTiempo(segundos) + " - " + intentos + " intentos";
    }
}
