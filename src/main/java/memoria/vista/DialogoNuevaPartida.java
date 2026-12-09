package memoria.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import memoria.modelo.Jugador;
import memoria.modelo.Nivel;

/** Diálogo para elegir modo (1 o 2 jugadores), nombres y nivel. Valida los datos antes de aceptar. */
public final class DialogoNuevaPartida extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JRadioButton unJugador = new JRadioButton("1 jugador", true);
    private final JRadioButton dosJugadores = new JRadioButton("2 jugadores");
    private final JTextField campoJugador1 = new JTextField("", 14);
    private final JTextField campoJugador2 = new JTextField("", 14);
    private final JComboBox<Nivel> comboNivel = new JComboBox<>(Nivel.values());
    private final JLabel mensajeError = new JLabel(" ");
    private transient ConfiguracionPartida resultado;

    public DialogoNuevaPartida(Frame propietario) {
        super(propietario, "Nuevo juego", true);
        construir();
    }

    /** Muestra el diálogo y devuelve la configuración elegida, o {@code null} si se canceló. */
    public ConfiguracionPartida pedir() {
        resultado = null;
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return resultado;
    }

    /** Configura el diálogo sin mostrarlo (se usa para generar capturas de documentación). */
    void prepararVista(boolean dos, String nombre1, String nombre2, Nivel nivel) {
        dosJugadores.setSelected(dos);
        unJugador.setSelected(!dos);
        campoJugador1.setText(nombre1);
        campoJugador2.setText(nombre2);
        campoJugador2.setEnabled(dos);
        comboNivel.setSelectedItem(nivel);
    }

    private void construir() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel contenido = new JPanel(new BorderLayout(0, 12));
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        contenido.setBackground(Tema.FONDO);

        JLabel titulo = new JLabel("Configura tu partida");
        titulo.setFont(Tema.TITULO);
        titulo.setForeground(Tema.TINTA);
        contenido.add(titulo, BorderLayout.NORTH);

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(unJugador);
        grupo.add(dosJugadores);
        unJugador.setOpaque(false);
        dosJugadores.setOpaque(false);
        unJugador.addActionListener(e -> campoJugador2.setEnabled(false));
        dosJugadores.addActionListener(e -> campoJugador2.setEnabled(true));
        campoJugador2.setEnabled(false);

        JPanel modo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        modo.setOpaque(false);
        modo.add(unJugador);
        modo.add(dosJugadores);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        agregarFila(formulario, 0, "Modo", modo);
        agregarFila(formulario, 1, "Jugador 1", campoJugador1);
        agregarFila(formulario, 2, "Jugador 2", campoJugador2);
        agregarFila(formulario, 3, "Nivel", comboNivel);
        contenido.add(formulario, BorderLayout.CENTER);

        mensajeError.setForeground(Tema.ERROR);
        mensajeError.setFont(Tema.PEQUENA);

        JButton cancelar = new JButton("Cancelar");
        JButton jugar = new JButton("Jugar");
        cancelar.addActionListener(e -> dispose());
        jugar.addActionListener(e -> aceptar());
        getRootPane().setDefaultButton(jugar);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(cancelar);
        botones.add(jugar);

        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setOpaque(false);
        pie.add(mensajeError, BorderLayout.NORTH);
        pie.add(botones, BorderLayout.SOUTH);
        contenido.add(pie, BorderLayout.SOUTH);

        setContentPane(contenido);
        setMinimumSize(new Dimension(380, 0));
        setResizable(false);
    }

    private void agregarFila(JPanel panel, int fila, String texto, java.awt.Component campo) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = fila;
        gc.insets = new Insets(5, 0, 5, 12);
        gc.anchor = GridBagConstraints.WEST;
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(Tema.NEGRITA);
        panel.add(etiqueta, gc);
        gc.gridx = 1;
        gc.insets = new Insets(5, 0, 5, 0);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        panel.add(campo, gc);
    }

    private void aceptar() {
        try {
            List<String> nombres = new ArrayList<>();
            nombres.add(Jugador.validarNombre(campoJugador1.getText()));
            if (dosJugadores.isSelected()) {
                String segundo = Jugador.validarNombre(campoJugador2.getText());
                if (segundo.equalsIgnoreCase(nombres.get(0))) {
                    throw new IllegalArgumentException("Los jugadores deben tener nombres distintos");
                }
                nombres.add(segundo);
            }
            resultado = new ConfiguracionPartida((Nivel) comboNivel.getSelectedItem(), nombres);
            dispose();
        } catch (IllegalArgumentException ex) {
            mensajeError.setText(ex.getMessage());
            pack();
        }
    }
}
