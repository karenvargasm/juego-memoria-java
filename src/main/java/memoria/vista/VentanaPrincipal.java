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
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

        PanelRedondeado tarjeta = new PanelRedondeado(new BorderLayout(18, 0), Tema.PANEL, 26, true);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(30, 30, 28, 22));

        JPanel texto = new JPanel();
        texto.setOpaque(false);
        texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS));
        JLabel categoria = new JLabel("UN MOMENTO PARA DESPEJAR LA MENTE");
        categoria.setFont(Tema.PEQUENA.deriveFont(java.awt.Font.BOLD, 10f));
        categoria.setForeground(Tema.ACENTO_OSCURO);
        categoria.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel titulo = new JLabel("<html>Encuentra las parejas.<br>Despierta tu memoria.</html>");
        titulo.setFont(Tema.GRANDE.deriveFont(31f));
        titulo.setForeground(Tema.TINTA);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel descripcion = new JLabel("<html>Observa, recuerda y encuentra cada pareja.<br>"
                + "Elige un nivel y juega a tu propio ritmo.</html>");
        descripcion.setFont(Tema.NORMAL);
        descripcion.setForeground(Tema.TINTA_SUAVE);
        descripcion.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton comenzar = new BotonAccion("Comenzar partida", BotonAccion.Variante.PRINCIPAL);
        comenzar.addActionListener(e -> controlador.nuevaPartida());
        comenzar.setAlignmentX(Component.LEFT_ALIGNMENT);

        texto.add(Box.createVerticalGlue());
        texto.add(categoria);
        texto.add(Box.createVerticalStrut(18));
        texto.add(titulo);
        texto.add(Box.createVerticalStrut(12));
        texto.add(descripcion);
        texto.add(Box.createVerticalStrut(22));
        texto.add(comenzar);
        texto.add(Box.createVerticalStrut(22));
        texto.add(crearEtiquetasCaracteristicas());
        texto.add(Box.createVerticalGlue());

        tarjeta.add(texto, BorderLayout.CENTER);
        tarjeta.add(new IlustracionCartas(), BorderLayout.EAST);
        panel.add(tarjeta, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearEtiquetasCaracteristicas() {
        JPanel etiquetas = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        etiquetas.setOpaque(false);
        etiquetas.add(crearEtiqueta("3 niveles"));
        etiquetas.add(crearEtiqueta("1 o 2 jugadores"));
        etiquetas.add(crearEtiqueta("Ranking"));
        etiquetas.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiquetas;
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.PEQUENA);
        etiqueta.setForeground(Tema.TINTA_SUAVE);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(Tema.FONDO);
        etiqueta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE, 1, true),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        return etiqueta;
    }

    private JPanel crearPanelLateral() {
        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(Tema.PANEL);
        lateral.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        lateral.setPreferredSize(new Dimension(310, 0));

        JLabel tituloPanel = new JLabel("TU PARTIDA");
        tituloPanel.setFont(Tema.PEQUENA.deriveFont(java.awt.Font.BOLD, 10f));
        tituloPanel.setForeground(Tema.TINTA_SUAVE);
        tituloPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        PanelRedondeado tarjetaTiempo = new PanelRedondeado(new BorderLayout(0, 3), Tema.ACENTO_CLARO, 18, false);
        tarjetaTiempo.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel tituloTiempo = new JLabel("TIEMPO RESTANTE", SwingConstants.CENTER);
        tituloTiempo.setFont(Tema.PEQUENA.deriveFont(java.awt.Font.BOLD, 10f));
        tituloTiempo.setForeground(Tema.ACENTO_OSCURO);
        etiquetaTiempo.setFont(Tema.GRANDE.deriveFont(38f));
        etiquetaTiempo.setForeground(Tema.TINTA);
        etiquetaTiempo.setAlignmentX(Component.CENTER_ALIGNMENT);
        etiquetaNivel.setFont(Tema.PEQUENA);
        etiquetaNivel.setForeground(Tema.TINTA_SUAVE);
        tarjetaTiempo.add(tituloTiempo, BorderLayout.NORTH);
        tarjetaTiempo.add(etiquetaTiempo, BorderLayout.CENTER);
        tarjetaTiempo.add(etiquetaNivel, BorderLayout.SOUTH);
        tarjetaTiempo.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjetaTiempo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));

        etiquetaIntentos.setFont(Tema.GRANDE.deriveFont(21f));
        etiquetaIntentos.setForeground(Tema.TINTA);
        etiquetaPares.setFont(Tema.GRANDE.deriveFont(21f));
        etiquetaPares.setForeground(Tema.ACENTO_OSCURO);
        JPanel estadisticas = new JPanel(new GridLayout(1, 2, 8, 0));
        estadisticas.setOpaque(false);
        estadisticas.add(crearTarjetaEstadistica("INTENTOS", etiquetaIntentos));
        estadisticas.add(crearTarjetaEstadistica("PAREJAS", etiquetaPares));
        estadisticas.setAlignmentX(Component.LEFT_ALIGNMENT);
        estadisticas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        panelJugadores.setLayout(new BoxLayout(panelJugadores, BoxLayout.Y_AXIS));
        panelJugadores.setOpaque(false);
        panelJugadores.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tituloJugadores = crearTituloSeccion("JUGADORES");
        JLabel tituloHistorial = crearTituloSeccion("MOVIMIENTOS");

        listaHistorial.setFont(Tema.PEQUENA.deriveFont(12f));
        listaHistorial.setVisibleRowCount(12);
        listaHistorial.setFocusable(false);
        listaHistorial.setBackground(Tema.FONDO);
        listaHistorial.setFixedCellHeight(25);
        listaHistorial.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
        listaHistorial.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                JLabel celda = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                celda.setForeground(Tema.TINTA);
                celda.setBackground(selected ? Tema.ACENTO_CLARO : (index % 2 == 0 ? Tema.PANEL : Tema.FONDO));
                celda.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
                return celda;
            }
        });
        JScrollPane scroll = new JScrollPane(listaHistorial, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        scroll.getViewport().setBackground(Tema.FONDO);

        lateral.add(tituloPanel);
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(tarjetaTiempo);
        lateral.add(Box.createVerticalStrut(12));
        lateral.add(estadisticas);
        lateral.add(Box.createVerticalStrut(18));
        lateral.add(tituloJugadores);
        lateral.add(Box.createVerticalStrut(6));
        lateral.add(alinear(panelJugadores));
        lateral.add(Box.createVerticalStrut(18));
        lateral.add(tituloHistorial);
        lateral.add(Box.createVerticalStrut(7));
        lateral.add(scroll);
        return lateral;
    }

    private JPanel crearTarjetaEstadistica(String titulo, JLabel valor) {
        PanelRedondeado tarjeta = new PanelRedondeado(new BorderLayout(0, 3), Tema.FONDO, 15, false);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(8, 5, 7, 5));
        JLabel etiqueta = new JLabel(titulo, SwingConstants.CENTER);
        etiqueta.setFont(Tema.PEQUENA.deriveFont(java.awt.Font.BOLD, 9f));
        etiqueta.setForeground(Tema.TINTA_SUAVE);
        tarjeta.add(etiqueta, BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tarjeta;
    }

    private JLabel crearTituloSeccion(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.PEQUENA.deriveFont(java.awt.Font.BOLD, 10f));
        etiqueta.setForeground(Tema.TINTA_SUAVE);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiqueta;
    }

    private static final class IlustracionCartas extends JPanel {
        private static final long serialVersionUID = 1L;

        private IlustracionCartas() {
            setOpaque(false);
            setPreferredSize(new Dimension(250, 210));
            setMinimumSize(new Dimension(190, 170));
            getAccessibleContext().setAccessibleName("Ilustración decorativa de cartas de memoria");
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pintarCarta(g2, 10, 49, 88, 124, -0.16, false, 0);
            pintarCarta(g2, 79, 20, 96, 136, 0.02, true, 7);
            pintarCarta(g2, 156, 48, 86, 122, 0.15, true, 12);
            g2.dispose();
        }

        private void pintarCarta(Graphics2D g2, int x, int y, int ancho, int alto,
                double angulo, boolean descubierta, int simbolo) {
            Graphics2D carta = (Graphics2D) g2.create();
            carta.rotate(angulo, x + ancho / 2.0, y + alto / 2.0);
            RoundRectangle2D forma = new RoundRectangle2D.Double(x + 2, y + 4, ancho, alto, 18, 18);
            carta.setColor(new Color(Tema.SOMBRA.getRed(), Tema.SOMBRA.getGreen(), Tema.SOMBRA.getBlue(), 28));
            carta.fill(forma);
            forma = new RoundRectangle2D.Double(x, y, ancho, alto, 18, 18);
            carta.setColor(descubierta ? Tema.TARJETA_FONDO : Tema.REVERSO);
            carta.fill(forma);
            carta.setColor(descubierta ? Tema.BORDE : Tema.REVERSO_CLARO);
            carta.draw(forma);
            if (descubierta) {
                double lado = Math.min(ancho, alto) * 0.62;
                DibujoSimbolo.dibujar(carta, simbolo, x + (ancho - lado) / 2.0, y + (alto - lado) / 2.0, lado);
            } else {
                carta.setColor(new Color(255, 255, 255, 205));
                carta.setFont(Tema.GRANDE.deriveFont(34f));
                String estrella = "✦";
                int textoAncho = carta.getFontMetrics().stringWidth(estrella);
                carta.drawString(estrella, x + (ancho - textoAncho) / 2, y + alto / 2 + 11);
            }
            carta.dispose();
        }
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
        panelLateral.setVisible(true);
        botonPista.setEnabled(true);
        revalidate();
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
        etiquetaTiempo.setForeground(restantes <= 10 && !partida.estado().haTerminado()
                ? Tema.ERROR
                : Tema.TINTA);
        Nivel nivel = partida.nivel();
        etiquetaNivel.setText("Nivel " + nivel.etiqueta());
        etiquetaIntentos.setText(String.valueOf(partida.intentosTotales()));
        etiquetaPares.setText(partida.paresEncontrados() + " / " + nivel.pares());

        panelJugadores.removeAll();
        Jugador actual = partida.jugadorActual();
        for (Jugador j : partida.jugadores()) {
            boolean esTurno = j == actual && !partida.estado().haTerminado();
            JLabel etiqueta = new JLabel((esTurno ? "●  " : "○  ") + j.nombre() + "  ·  " + j.pares()
                    + (j.pares() == 1 ? " pareja" : " parejas"));
            etiqueta.setFont(esTurno ? Tema.NEGRITA : Tema.NORMAL);
            etiqueta.setForeground(esTurno ? Tema.ACENTO_OSCURO : Tema.TINTA_SUAVE);
            etiqueta.setOpaque(true);
            etiqueta.setBackground(esTurno ? Tema.ACENTO_CLARO : Tema.FONDO);
            etiqueta.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
            etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
            etiqueta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            panelJugadores.add(etiqueta);
            panelJugadores.add(Box.createVerticalStrut(5));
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
        boolean mensajePista = mensaje.startsWith("Pista:")
                || mensaje.startsWith("Aún no has visto ninguna pareja");
        barraEstado.setForeground(mensajePista ? Tema.ACENTO_OSCURO : Tema.TINTA_SUAVE);
        barraEstado.setBackground(mensajePista ? Tema.PISTA_FONDO : Tema.PANEL);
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
