package memoria.vista;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

import javax.swing.SwingUtilities;

import memoria.controlador.JuegoController;
import memoria.modelo.Carta;
import memoria.modelo.EstadoPartida;
import memoria.modelo.PartidaMemoria;
import memoria.modelo.Tablero;
import memoria.persistencia.RepositorioPuntuaciones;

/**
 * Prueba de humo de la interfaz con temporizadores reales (requiere entorno
 * gráfico; en Linux sin pantalla: {@code xvfb-run -a java -cp out/test memoria.vista.PruebaHumoControlador}).
 * Verifica que el reloj avance y que las cartas distintas se oculten solas.
 */
public final class PruebaHumoControlador {

    private PruebaHumoControlador() {
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempFile("humo", ".csv");
        Files.delete(tmp);
        JuegoController[] c = new JuegoController[1];
        SwingUtilities.invokeAndWait(() -> {
            c[0] = new JuegoController(new RepositorioPuntuaciones(tmp), new Random(3));
            c[0].iniciar(false);
            c[0].iniciarPartida(memoria.modelo.Nivel.FACIL, Arrays.asList("Ana", "Luis"));
        });
        final PartidaMemoria p = c[0].partida();
        final Tablero t = p.tablero();
        // dos cartas distintas
        Carta a = t.obtener(0, 0);
        Carta b = null;
        for (int i = 1; i < 12 && b == null; i++) {
            Carta x = t.obtener(i / 4, i % 4);
            if (x.idSimbolo() != a.idSimbolo()) {
                b = x;
            }
        }
        final Carta segunda = b;
        SwingUtilities.invokeAndWait(() -> {
            c[0].elegirCarta(a.fila(), a.columna());
            c[0].elegirCarta(segunda.fila(), segunda.columna());
        });
        comprobar(p.estado() == EstadoPartida.ESPERANDO_OCULTAR, "debe esperar para ocultar");
        Thread.sleep(1300);
        comprobar(p.estado() == EstadoPartida.EN_CURSO, "debió ocultar las cartas solo");
        comprobar(!a.estaVolteada() && !segunda.estaVolteada(), "cartas ocultas");
        comprobar("Luis".equals(p.jugadorActual().nombre()), "debió pasar el turno");
        comprobar(p.segundosTranscurridos() >= 1, "el reloj debió avanzar");
        System.out.println("Prueba de humo del controlador: OK (segundos=" + p.segundosTranscurridos() + ")");
        System.exit(0);
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) {
            System.out.println("FALLO: " + mensaje);
            System.exit(1);
        }
    }
}
