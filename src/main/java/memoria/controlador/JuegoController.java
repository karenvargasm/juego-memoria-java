package memoria.controlador;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Random;

import javax.swing.Timer;

import memoria.modelo.Carta;
import memoria.modelo.EstadoPartida;
import memoria.modelo.Jugador;
import memoria.modelo.MovimientoInvalidoException;
import memoria.modelo.Nivel;
import memoria.modelo.PartidaMemoria;
import memoria.modelo.Puntuacion;
import memoria.modelo.ResultadoJugada;
import memoria.persistencia.PersistenciaException;
import memoria.persistencia.RepositorioPuntuaciones;
import memoria.vista.ConfiguracionPartida;
import memoria.vista.VentanaPrincipal;

/**
 * Controlador (patrón MVC): recibe las acciones del usuario desde la vista,
 * las traduce a operaciones sobre el modelo ({@link PartidaMemoria}) y le
 * pide a la vista que se redibuje. También administra los temporizadores:
 * el reloj de la partida (1 s), la pausa antes de ocultar dos cartas
 * distintas y la duración del resaltado de la pista.
 */
public class JuegoController {

    /** Ubicación por defecto del archivo de puntuaciones. */
    public static final Path ARCHIVO_PUNTUACIONES = Paths.get("datos", "puntuaciones.csv");

    private static final int PAUSA_OCULTAR_MS = 900;
    private static final int DURACION_PISTA_MS = 1600;

    private final RepositorioPuntuaciones repositorio;
    private final Random azar;
    private final VentanaPrincipal vista;
    private final Timer reloj;
    private final Timer pausaOcultar;
    private final Timer finPista;

    private PartidaMemoria partida;
    private Carta[] cartasConPista;

    public JuegoController(RepositorioPuntuaciones repositorio, Random azar) {
        this.repositorio = repositorio;
        this.azar = azar;
        this.vista = new VentanaPrincipal(this);
        this.reloj = new Timer(1000, e -> alPasarSegundo());
        this.pausaOcultar = new Timer(PAUSA_OCULTAR_MS, e -> alTerminarPausa());
        this.pausaOcultar.setRepeats(false);
        this.finPista = new Timer(DURACION_PISTA_MS, e -> quitarPista());
        this.finPista.setRepeats(false);
    }

    /** Muestra la ventana; opcionalmente abre enseguida el diálogo de nueva partida. */
    public void iniciar(boolean abrirDialogoNuevaPartida) {
        try {
            int ignoradas = repositorio.cargar();
            if (ignoradas > 0) {
                vista.setMensaje("Aviso: se ignoraron " + ignoradas + " líneas dañadas del archivo de puntuaciones.");
            }
        } catch (PersistenciaException e) {
            vista.setMensaje("No se pudieron cargar las puntuaciones: " + e.getMessage());
        }
        if (partida == null) {
            vista.setMensaje("Pulsa «Nuevo juego» para empezar.");
        }
        vista.setVisible(true);
        if (abrirDialogoNuevaPartida) {
            nuevaPartida();
        }
    }

    public VentanaPrincipal vista() {
        return vista;
    }

    public PartidaMemoria partida() {
        return partida;
    }

    // ------------------------------------------------------------------
    // Acciones del usuario
    // ------------------------------------------------------------------

    /** Abre el diálogo de configuración y, si se acepta, inicia una partida nueva. */
    public void nuevaPartida() {
        ConfiguracionPartida configuracion = vista.pedirNuevaPartida();
        if (configuracion != null) {
            iniciarPartida(configuracion.nivel(), configuracion.nombres());
        }
    }

    /** Inicia una partida con los datos indicados. */
    public void iniciarPartida(Nivel nivel, java.util.List<String> nombres) {
        detenerTemporizadores();
        try {
            partida = new PartidaMemoria(nivel, nombres, azar);
        } catch (IllegalArgumentException e) {
            vista.mostrarError("No se pudo crear la partida: " + e.getMessage());
            return;
        }
        vista.mostrarPartida(partida);
        vista.setMensaje("Turno de " + partida.jugadorActual().nombre() + ": elige una carta.");
        reloj.start();
    }

    /** Se llama cuando el usuario pulsa una carta. */
    public void elegirCarta(int fila, int columna) {
        if (partida == null) {
            return;
        }
        try {
            ResultadoJugada resultado = partida.voltear(fila, columna);
            quitarPista();
            vista.refrescar(partida);
            switch (resultado) {
                case PRIMERA_CARTA:
                    vista.setMensaje("Ahora elige la segunda carta.");
                    break;
                case PAREJA_ENCONTRADA:
                    vista.setMensaje("¡Pareja encontrada! " + partida.jugadorActual().nombre() + " sigue jugando.");
                    break;
                default:
                    vista.setMensaje("No coinciden…");
                    pausaOcultar.restart();
                    break;
            }
            if (partida.estado() == EstadoPartida.GANADA) {
                terminarPartida();
            }
        } catch (MovimientoInvalidoException e) {
            vista.setMensaje(e.getMessage());
        }
    }

    /** Resalta una pareja ya vista (si existe). Cuesta un intento. */
    public void pedirPista() {
        if (partida == null || partida.estado() != EstadoPartida.EN_CURSO) {
            return;
        }
        Optional<Carta[]> pista = partida.pista();
        if (pista.isPresent()) {
            quitarPista();
            cartasConPista = pista.get();
            vista.resaltarCartas(cartasConPista, true);
            vista.refrescar(partida);
            vista.setMensaje("Pista: estas dos cartas forman pareja (+1 intento).");
            finPista.restart();
        } else {
            vista.setMensaje("Aún no has visto ninguna pareja: descubre más cartas.");
        }
    }

    public void mostrarRanking() {
        vista.mostrarRanking(repositorio, partida == null ? Nivel.MEDIO : partida.nivel());
    }

    // ------------------------------------------------------------------
    // Temporizadores
    // ------------------------------------------------------------------

    private void alPasarSegundo() {
        partida.tick();
        vista.refrescar(partida);
        if (partida.estado() == EstadoPartida.TIEMPO_AGOTADO) {
            terminarPartida();
        }
    }

    private void alTerminarPausa() {
        partida.ocultarSeleccion();
        vista.refrescar(partida);
        if (!partida.estado().haTerminado()) {
            vista.setMensaje("Turno de " + partida.jugadorActual().nombre() + ": elige una carta.");
        }
    }

    private void quitarPista() {
        if (cartasConPista != null) {
            vista.resaltarCartas(cartasConPista, false);
            cartasConPista = null;
        }
    }

    private void detenerTemporizadores() {
        reloj.stop();
        pausaOcultar.stop();
        finPista.stop();
        quitarPista();
    }

    // ------------------------------------------------------------------
    // Fin de la partida
    // ------------------------------------------------------------------

    private void terminarPartida() {
        detenerTemporizadores();
        vista.habilitarTablero(false);
        vista.refrescar(partida);

        StringBuilder mensaje = new StringBuilder();
        String titulo;
        if (partida.estado() == EstadoPartida.TIEMPO_AGOTADO) {
            titulo = "Se acabó el tiempo";
            mensaje.append("Encontraste ").append(partida.paresEncontrados()).append(" de ")
                    .append(partida.nivel().pares()).append(" parejas.");
        } else {
            titulo = "¡Partida terminada!";
            mensaje.append(resumenGanadores());
            mensaje.append("\nTiempo: ").append(Puntuacion.formatearTiempo(partida.segundosTranscurridos()))
                    .append(" · Intentos: ").append(partida.intentosTotales());
            mensaje.append(registrarPuntuacion());
        }
        vista.setMensaje(titulo);
        vista.mostrarInfo(titulo, mensaje.toString());
    }

    private String resumenGanadores() {
        if (!partida.esDosJugadores()) {
            return "¡Felicidades, " + partida.jugadorActual().nombre() + "! Encontraste todas las parejas.";
        }
        StringBuilder sb = new StringBuilder();
        for (Jugador j : partida.clasificacion()) {
            sb.append(j.nombre()).append(": ").append(j.pares()).append(" parejas\n");
        }
        if (partida.ganadores().tamano() > 1) {
            sb.append("¡Empate!");
        } else {
            sb.append("¡Ganó ").append(partida.ganadores().obtener(0).nombre()).append("!");
        }
        return sb.toString();
    }

    /** Guarda la puntuación en el ranking y devuelve el texto informativo para el usuario. */
    private String registrarPuntuacion() {
        Optional<Puntuacion> puntuacion = partida.puntuacionFinal(LocalDate.now());
        if (!puntuacion.isPresent()) {
            return "";
        }
        Puntuacion p = puntuacion.get();
        try {
            boolean guardada = repositorio.registrar(p);
            int posicion = repositorio.posicion(p.nivel(), p.jugador());
            if (guardada) {
                return "\n\nNuevo récord personal. Posición en el ranking " + p.nivel().etiqueta() + ": " + posicion;
            }
            return "\n\nNo superaste tu mejor marca de este nivel (posición " + posicion + ").";
        } catch (PersistenciaException e) {
            vista.mostrarError("No se pudo guardar la puntuación: " + e.getMessage());
            return "\n\n(La puntuación no se pudo guardar.)";
        }
    }
}
