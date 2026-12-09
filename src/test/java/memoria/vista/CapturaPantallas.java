package memoria.vista;

import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import memoria.controlador.JuegoController;
import memoria.modelo.Carta;
import memoria.modelo.Nivel;
import memoria.modelo.PartidaMemoria;
import memoria.modelo.Puntuacion;
import memoria.modelo.Tablero;
import memoria.persistencia.RepositorioPuntuaciones;

/**
 * Herramienta de documentación: genera las capturas de pantalla del informe
 * dibujando la interfaz real en imágenes PNG (usa datos de ejemplo).
 *
 * <pre>xvfb-run -a java -cp out/test memoria.vista.CapturaPantallas docs/img</pre>
 */
public final class CapturaPantallas {

    private static File carpeta;

    private CapturaPantallas() {
    }

    public static void main(String[] args) throws Exception {
        carpeta = new File(args.length > 0 ? args[0] : "docs/img");
        carpeta.mkdirs();
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

        Path temporal = Files.createTempFile("capturas", ".csv");
        Files.delete(temporal);
        final RepositorioPuntuaciones repo = new RepositorioPuntuaciones(temporal);
        LocalDate f = LocalDate.of(2026, 12, 5);
        repo.registrar(new Puntuacion("Ana", Nivel.MEDIO, 58, 17, f));
        repo.registrar(new Puntuacion("Luis", Nivel.MEDIO, 64, 15, f));
        repo.registrar(new Puntuacion("Carla", Nivel.MEDIO, 64, 19, f.plusDays(1)));
        repo.registrar(new Puntuacion("Beto", Nivel.MEDIO, 91, 26, f.plusDays(2)));
        repo.registrar(new Puntuacion("Diego", Nivel.MEDIO, 103, 31, f.plusDays(3)));
        repo.registrar(new Puntuacion("Eva", Nivel.FACIL, 27, 9, f));

        final JuegoController[] holder = new JuegoController[1];
        SwingUtilities.invokeAndWait(() -> {
            holder[0] = new JuegoController(repo, new Random(7));
            holder[0].iniciar(false);
        });
        final JuegoController c = holder[0];
        JFrame ventana = c.vista();

        // 0. Bienvenida
        capturar(ventana.getRootPane(), "00_bienvenida");

        // 1. Diálogo de nueva partida
        SwingUtilities.invokeAndWait(() -> {
            DialogoNuevaPartida d = new DialogoNuevaPartida(ventana);
            d.prepararVista(true, "Ana", "Luis", Nivel.MEDIO);
            d.pack();
            capturar(d.getRootPane(), "01_nuevo_juego");
        });
        SwingUtilities.invokeAndWait(() -> {
            DialogoNuevaPartida d = new DialogoNuevaPartida(ventana);
            d.prepararVista(false, "Ana", "", Nivel.MEDIO);
            d.pack();
            capturar(d.getRootPane(), "01_nuevo_juego_individual");
        });

        // 2. Partida en curso (1 jugador, nivel medio)
        SwingUtilities.invokeAndWait(() -> {
            c.iniciarPartida(Nivel.MEDIO, Arrays.asList("Ana"));
            PartidaMemoria p = c.partida();
            List<Carta[]> pares = parejas(p.tablero());
            for (int i = 0; i < 3; i++) {
                c.elegirCarta(pares.get(i)[0].fila(), pares.get(i)[0].columna());
                c.elegirCarta(pares.get(i)[1].fila(), pares.get(i)[1].columna());
            }
            // un fallo ya ocultado y una carta volteada a la espera de la segunda
            c.elegirCarta(pares.get(3)[0].fila(), pares.get(3)[0].columna());
            c.elegirCarta(pares.get(4)[0].fila(), pares.get(4)[0].columna());
            p.ocultarSeleccion();
            c.elegirCarta(pares.get(5)[0].fila(), pares.get(5)[0].columna());
            for (int t = 0; t < 41; t++) {
                p.tick();
            }
            ventana.setSize(1000, 680);
            ventana.validate();
            c.vista().refrescar(p);
        });
        capturarDespuesDeAnimacion(ventana.getRootPane(), "02_partida_en_curso");

        // 3. Pista: se descubre la gemela de una carta ya vista y se pide ayuda
        SwingUtilities.invokeAndWait(() -> {
            PartidaMemoria p = c.partida();
            List<Carta[]> pares = parejas(p.tablero());
            c.elegirCarta(pares.get(4)[1].fila(), pares.get(4)[1].columna()); // falla contra la carta volteada
            p.ocultarSeleccion();
            c.vista().refrescar(p);
            c.pedirPista();
        });
        capturarDespuesDeAnimacion(ventana.getRootPane(), "03_pista");

        // 4. Dos jugadores
        SwingUtilities.invokeAndWait(() -> {
            c.iniciarPartida(Nivel.FACIL, Arrays.asList("Ana", "Luis"));
            PartidaMemoria p = c.partida();
            List<Carta[]> pares = parejas(p.tablero());
            c.elegirCarta(pares.get(0)[0].fila(), pares.get(0)[0].columna());
            c.elegirCarta(pares.get(0)[1].fila(), pares.get(0)[1].columna());
            c.elegirCarta(pares.get(1)[0].fila(), pares.get(1)[0].columna());
            c.elegirCarta(pares.get(2)[0].fila(), pares.get(2)[0].columna());
            p.ocultarSeleccion();
            c.elegirCarta(pares.get(3)[0].fila(), pares.get(3)[0].columna());
            c.elegirCarta(pares.get(3)[1].fila(), pares.get(3)[1].columna());
            c.elegirCarta(pares.get(1)[0].fila(), pares.get(1)[0].columna());
            for (int t = 0; t < 33; t++) {
                p.tick();
            }
            c.vista().refrescar(p);
        });
        capturarDespuesDeAnimacion(ventana.getRootPane(), "04_dos_jugadores");

        // 5. Partida ganada (todas las parejas encontradas)
        SwingUtilities.invokeAndWait(() -> {
            c.iniciarPartida(Nivel.DIFICIL, Arrays.asList("Ana"));
            PartidaMemoria p = c.partida();
            for (int t = 0; t < 95; t++) {
                p.tick();
            }
            try {
                for (Carta[] par : parejas(p.tablero())) {
                    p.voltear(par[0].fila(), par[0].columna());
                    p.voltear(par[1].fila(), par[1].columna());
                }
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
            c.vista().refrescar(p);
            c.vista().setMensaje("¡Partida terminada!");
        });
        capturarDespuesDeAnimacion(ventana.getRootPane(), "05_partida_ganada");

        // 6. Ranking
        SwingUtilities.invokeAndWait(() -> {
            DialogoRanking d = new DialogoRanking(ventana, repo, Nivel.MEDIO);
            capturar(d.getRootPane(), "06_ranking");
        });

        Files.deleteIfExists(temporal);
        System.exit(0);
    }

    /** Agrupa las cartas del tablero por símbolo: cada elemento es una pareja. */
    private static List<Carta[]> parejas(Tablero t) {
        List<Carta[]> resultado = new ArrayList<>();
        for (int i = 0; i < 18; i++) {
            Carta primera = null;
            for (int f = 0; f < t.filas(); f++) {
                for (int c = 0; c < t.columnas(); c++) {
                    Carta carta = t.obtener(f, c);
                    if (carta.idSimbolo() == i) {
                        if (primera == null) {
                            primera = carta;
                        } else {
                            resultado.add(new Carta[] {primera, carta});
                        }
                    }
                }
            }
        }
        return resultado;
    }

    private static void capturar(Component componente, String nombre) {
        java.awt.Window ventana = SwingUtilities.getWindowAncestor(componente);
        if (ventana != null) {
            ventana.validate();
        }
        int ancho = componente.getWidth();
        int alto = componente.getHeight();
        BufferedImage img = new BufferedImage(ancho * 2, alto * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(2, 2);
        componente.printAll(g);
        g.dispose();
        try {
            ImageIO.write(img, "png", new File(carpeta, nombre + ".png"));
            System.out.println("Captura: " + nombre + ".png");
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void capturarDespuesDeAnimacion(Component componente, String nombre) throws Exception {
        Thread.sleep(350);
        SwingUtilities.invokeAndWait(() -> capturar(componente, nombre));
    }
}
