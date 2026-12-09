package memoria.vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import memoria.controlador.JuegoController;
import memoria.modelo.Carta;
import memoria.modelo.Jugador;
import memoria.modelo.Movimiento;
import memoria.modelo.Nivel;
import memoria.modelo.PartidaMemoria;
import memoria.modelo.Puntuacion;
import memoria.persistencia.RepositorioPuntuaciones;

/**
 * Ventana principal (vista del patrón MVC). No contiene lógica del juego:
 * lee el estado del modelo para dibujarlo y reenvía las acciones del usuario
 * al controlador.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String PANTALLA_BIENVENIDA = "bienvenida";
    private static final String PANTALLA_TABLERO = "tablero";

    private final transient JuegoController controlador;

    private final CardLayout pantallas = new CardLayout();
    private final JPanel zonaCentral = new JPanel(pantallas);
    private final JPanel contenedorTablero = new JPanel(new BorderLayout());
    private PanelTablero panelTablero;
    private JPanel panelLateral;

    private final JLabel etiquetaTiempo = new JLabel("--:--", SwingConstants.CENTER);
    private final JLabel etiquetaNivel = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel etiquetaIntentos = new JLabel("0", SwingConstants.CENTER);
    private final JLabel etiquetaPares = new JLabel("0 / 0", SwingConstants.CENTER);
    private final JPanel panelJugadores = new JPanel();
    private final DefaultListModel<String> modeloHistorial = new DefaultListModel<>();
    private final JList<String> listaHistorial = new JList<>(modeloHistorial);
    private final JLabel barraEstado = new JLabel(" ");
    private final JButton botonPista = new BotonAccion("Pista", BotonAccion.Variante.CABECERA);

    public VentanaPrincipal(JuegoController controlador) {
        super("Memoria — Estructuras de Datos");
        this.controlador = controlador;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setJMenuBar(crearMenu());

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FONDO);
        raiz.add(crearBarraSuperior(), BorderLayout.NORTH);

        zonaCentral.setOpaque(false);
        zonaCentral.add(crearBienvenida(), PANTALLA_BIENVENIDA);
        contenedorTablero.setOpaque(false);
        zonaCentral.add(contenedorTablero, PANTALLA_TABLERO);
        raiz.add(zonaCentral, BorderLayout.CENTER);
        panelLateral = crearPanelLateral();
        panelLateral.setVisible(false);
        raiz.add(panelLateral, BorderLayout.EAST);

        barraEstado.setFont(Tema.NORMAL);
        barraEstado.setForeground(Tema.TINTA_SUAVE);
        barraEstado.setOpaque(true);
        barraEstado.setBackground(Tema.PANEL);
        barraEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        raiz.add(barraEstado, BorderLayout.SOUTH);

        setContentPane(raiz);
        setMinimumSize(new Dimension(980, 650));
        setSize(1120, 740);
        setLocationRelativeTo(null);
        botonPista.setEnabled(false);
    }

    // ------------------------------------------------------------------
    // Construcción de la interfaz
    // ------------------------------------------------------------------

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();
        barra.setBackground(Tema.PANEL);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE));
        JMenu juego = new JMenu("Juego");
        juego.setFont(Tema.NORMAL);
        juego.setForeground(Tema.TINTA);
        juego.setMnemonic(KeyEvent.VK_J);
        juego.add(elemento("Nuevo juego", KeyEvent.VK_N, e -> controlador.nuevaPartida()));
        juego.add(elemento("Pista", KeyEvent.VK_H, e -> controlador.pedirPista()));
        juego.add(elemento("Ranking", KeyEvent.VK_R, e -> controlador.mostrarRanking()));
        juego.addSeparator();
        juego.add(elemento("Salir", KeyEvent.VK_Q, e -> dispose()));
        barra.add(juego);

        JMenu ayuda = new JMenu("Ayuda");
        ayuda.setFont(Tema.NORMAL);
        ayuda.setForeground(Tema.TINTA);
        ayuda.setMnemonic(KeyEvent.VK_A);
        JMenuItem comoJugar = new JMenuItem("Cómo jugar");
        comoJugar.addActionListener(e -> mostrarInfo("Cómo jugar",
                "Voltea dos cartas por turno e intenta encontrar parejas iguales.\n\n"
                        + "• Si coinciden, se quedan descubiertas y sigues jugando.\n"
                        + "• Si no coinciden, se ocultan y pasa el turno (modo 2 jugadores).\n"
                        + "• Debes encontrar todas las parejas antes de que se acabe el tiempo.\n"
                        + "• «Pista» resalta una pareja ya vista, pero cuenta como un intento.\n"
                        + "• Ganas un lugar en el ranking según tu tiempo y tus intentos."));
        ayuda.add(comoJugar);
        JMenuItem acerca = new JMenuItem("Acerca de");
        acerca.addActionListener(e -> mostrarInfo("Acerca de",
                "Juego de Memoria\nProyecto final de SIS-211 Estructuras de Datos\n\n"
                        + "Estructuras: matriz, pila, lista enlazada, cola circular y árbol binario de búsqueda."));
        ayuda.add(acerca);
        barra.add(ayuda);
        return barra;
    }

    private JMenuItem elemento(String texto, int tecla, java.awt.event.ActionListener accion) {
        JMenuItem item = new JMenuItem(texto);
        item.setAccelerator(KeyStroke.getKeyStroke(tecla, java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        item.addActionListener(accion);
        return item;
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout(24, 0));
        barra.setBackground(Tema.REVERSO);
        barra.setBorder(BorderFactory.createEmptyBorder(13, 22, 13, 22));

        JPanel marca = new JPanel();
        marca.setOpaque(false);
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        JLabel subtitulo = new JLabel("JUEGO DE PAREJAS  ·  SIS-211");
        subtitulo.setFont(Tema.PEQUENA.deriveFont(java.awt.Font.BOLD, 10f));
        subtitulo.setForeground(new Color(0xC5C1F0));
        JLabel titulo = new JLabel("Memoria");
        titulo.setFont(Tema.TITULO.deriveFont(21f));
        titulo.setForeground(Color.WHITE);
        marca.add(subtitulo);
        marca.add(Box.createVerticalStrut(2));
        marca.add(titulo);
        barra.add(marca, BorderLayout.WEST);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        JButton nuevo = new BotonAccion("Nuevo juego", BotonAccion.Variante.PRINCIPAL);
        nuevo.addActionListener(e -> controlador.nuevaPartida());
        botonPista.setToolTipText("Revela brevemente una pareja que ya descubriste.");
        botonPista.addActionListener(e -> controlador.pedirPista());
        JButton ranking = new BotonAccion("Ranking", BotonAccion.Variante.CABECERA);
        ranking.addActionListener(e -> controlador.mostrarRanking());
        botones.add(nuevo);
        botones.add(botonPista);
        botones.add(ranking);
        barra.add(botones, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearBienvenida() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(Box.createVerticalGlue());
        JLabel t = new JLabel("¿Qué tan buena es tu memoria?");
        t.setFont(Tema.GRANDE);
        t.setForeground(Tema.TINTA);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel s = new JLabel("Pulsa «Nuevo juego» (Ctrl+N) para empezar.");
        s.setFont(Tema.NORMAL);
        s.setForeground(Tema.TINTA_SUAVE);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(t);
        panel.add(Box.createVerticalStrut(10));
        panel.add(s);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel crearPanelLateral() {
        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(Tema.PANEL);
        lateral.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        lateral.setPreferredSize(new Dimension(300, 0));

        etiquetaTiempo.setFont(Tema.GRANDE.deriveFont(40f));
        etiquetaTiempo.setForeground(Tema.TINTA);
        etiquetaTiempo.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiquetaTiempo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        etiquetaNivel.setFont(Tema.PEQUENA);
        etiquetaNivel.setForeground(Tema.TINTA_SUAVE);
        etiquetaNivel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        etiquetaNivel.setAlignmentX(Component.LEFT_ALIGNMENT);
        etiquetaIntentos.setFont(Tema.NEGRITA);
        etiquetaPares.setFont(Tema.NEGRITA);

        panelJugadores.setLayout(new java.awt.GridLayout(0, 1, 0, 2));
        panelJugadores.setOpaque(false);

        JLabel tituloHistorial = new JLabel("Historial de movimientos");
        tituloHistorial.setFont(Tema.NEGRITA);

        listaHistorial.setFont(Tema.PEQUENA);
        listaHistorial.setVisibleRowCount(10);
        listaHistorial.setFocusable(false);
        JScrollPane scroll = new JScrollPane(listaHistorial, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        lateral.add(etiquetaTiempo);
        lateral.add(etiquetaNivel);
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(alinear(etiquetaIntentos));
        lateral.add(Box.createVerticalStrut(4));
        lateral.add(alinear(etiquetaPares));
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(alinear(panelJugadores));
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(alinear(tituloHistorial));
        lateral.add(Box.createVerticalStrut(6));
        lateral.add(scroll);
        return lateral;
    }

    private static <T extends Component> T alinear(T componente) {
        ((javax.swing.JComponent) componente).setAlignmentX(Component.LEFT_ALIGNMENT);
        return componente;
    }

    // ------------------------------------------------------------------
    // API que usa el controlador
    // ------------------------------------------------------------------

    /** Construye el tablero de una partida nueva y lo muestra. */
    public void mostrarPartida(PartidaMemoria partida) {
        contenedorTablero.removeAll();
        panelTablero = new PanelTablero(partida.tablero(), controlador::elegirCarta);
        contenedorTablero.add(panelTablero, BorderLayout.CENTER);
        modeloHistorial.clear();
        pantallas.show(zonaCentral, PANTALLA_TABLERO);
        botonPista.setEnabled(true);
        contenedorTablero.revalidate();
        contenedorTablero.repaint();
        refrescar(partida);
    }

    /** Actualiza tablero, contadores, jugadores e historial según el estado del modelo. */
    public void refrescar(PartidaMemoria partida) {
        if (panelTablero != null) {
            panelTablero.refrescar();
        }
        int restantes = partida.segundosRestantes();
        etiquetaTiempo.setText(Puntuacion.formatearTiempo(restantes));
        etiquetaTiempo.setForeground(restantes <= 10 && !partida.estado().haTerminado() ? Tema.ERROR : Tema.TINTA);
        Nivel nivel = partida.nivel();
        etiquetaNivel.setText("Nivel " + nivel.etiqueta() + " · tiempo restante");
        etiquetaIntentos.setText("Intentos: " + partida.intentosTotales());
        etiquetaPares.setText("Parejas: " + partida.paresEncontrados() + " / " + nivel.pares());

        panelJugadores.removeAll();
        Jugador actual = partida.jugadorActual();
        for (Jugador j : partida.jugadores()) {
            boolean esTurno = j == actual && !partida.estado().haTerminado();
            JLabel etiqueta = new JLabel((esTurno ? "▶ " : "   ") + j.nombre() + " — " + j.pares()
                    + (j.pares() == 1 ? " pareja" : " parejas"));
            etiqueta.setFont(esTurno ? Tema.NEGRITA : Tema.NORMAL);
            etiqueta.setForeground(esTurno ? Tema.ACENTO_OSCURO : Tema.TINTA);
            etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
            panelJugadores.add(etiqueta);
        }
        panelJugadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, panelJugadores.getPreferredSize().height));
        panelJugadores.revalidate();
        panelJugadores.repaint();

        if (modeloHistorial.size() != partida.historial().tamano()) {
            modeloHistorial.clear();
            for (Movimiento m : partida.historial()) {
                modeloHistorial.addElement(m.toString());
            }
            if (!modeloHistorial.isEmpty()) {
                listaHistorial.ensureIndexIsVisible(modeloHistorial.size() - 1);
            }
        }
        botonPista.setEnabled(!partida.estado().haTerminado());
    }

    public void resaltarCartas(Carta[] cartas, boolean resaltar) {
        if (panelTablero != null) {
            panelTablero.resaltar(cartas, resaltar);
        }
    }

    public void habilitarTablero(boolean habilitado) {
        if (panelTablero != null) {
            panelTablero.habilitar(habilitado);
        }
    }

    public void setMensaje(String mensaje) {
        barraEstado.setForeground(Tema.TINTA);
        barraEstado.setText(mensaje);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarInfo(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Pide configuración de la nueva partida; {@code null} si el usuario cancela. */
    public ConfiguracionPartida pedirNuevaPartida() {
        return new DialogoNuevaPartida(this).pedir();
    }

    public void mostrarRanking(RepositorioPuntuaciones repositorio, Nivel nivelInicial) {
        new DialogoRanking(this, repositorio, nivelInicial).setVisible(true);
    }
}
