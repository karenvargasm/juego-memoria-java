package memoria.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import memoria.modelo.Nivel;
import memoria.modelo.Puntuacion;
import memoria.persistencia.RepositorioPuntuaciones;

/** Muestra el ranking de cada nivel (mejor tiempo y, a igualdad, menos intentos). */
public final class DialogoRanking extends JDialog {

    private static final long serialVersionUID = 1L;

    public DialogoRanking(Frame propietario, RepositorioPuntuaciones repositorio, Nivel nivelInicial) {
        super(propietario, "Ranking de puntuaciones", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(Tema.NEGRITA);
        for (Nivel nivel : Nivel.values()) {
            pestanas.addTab(nivel.etiqueta(), crearPestana(repositorio, nivel));
        }
        pestanas.setSelectedIndex(nivelInicial.ordinal());

        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(e -> dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        pie.add(cerrar);

        JPanel contenido = new JPanel(new BorderLayout(0, 8));
        contenido.setBackground(Tema.FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
        contenido.add(pestanas, BorderLayout.CENTER);
        contenido.add(pie, BorderLayout.SOUTH);
        setContentPane(contenido);
        getRootPane().setDefaultButton(cerrar);
        setPreferredSize(new Dimension(560, 400));
        pack();
        setLocationRelativeTo(propietario);
    }

    private JPanel crearPestana(RepositorioPuntuaciones repositorio, Nivel nivel) {
        String[] columnas = {"#", "Jugador", "Tiempo", "Intentos", "Fecha"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        Puntuacion[] ranking = repositorio.ranking(nivel);
        for (int i = 0; i < ranking.length; i++) {
            Puntuacion p = ranking[i];
            modelo.addRow(new Object[] {i + 1, p.jugador(), Puntuacion.formatearTiempo(p.segundos()), p.intentos(),
                    p.fecha()});
        }
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setFont(Tema.NORMAL);
        tabla.getTableHeader().setFont(Tema.NEGRITA);
        tabla.setFillsViewportHeight(true);
        tabla.setShowGrid(false);
        DefaultTableCellRenderer centro = new DefaultTableCellRenderer();
        centro.setHorizontalAlignment(SwingConstants.CENTER);
        for (int c : new int[] {0, 2, 3, 4}) {
            tabla.getColumnModel().getColumn(c).setCellRenderer(centro);
        }
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);

        String detalle = ranking.length == 0
                ? "Aún no hay partidas ganadas en este nivel."
                : "Jugadores registrados: " + repositorio.cantidad(nivel) + "  ·  altura del árbol (ABB): "
                        + repositorio.alturaArbol(nivel);
        JLabel pie = new JLabel(detalle);
        pie.setFont(Tema.PEQUENA);
        pie.setForeground(Tema.TINTA_SUAVE);
        pie.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 0));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }
}
