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
import java.awt.Component;
import java.awt.Color;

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
        pestanas.setBackground(Tema.PANEL);
        pestanas.setForeground(Tema.TINTA);
        for (Nivel nivel : Nivel.values()) {
            pestanas.addTab(nivel.etiqueta(), crearPestana(repositorio, nivel));
        }
        pestanas.setSelectedIndex(nivelInicial.ordinal());

        JButton cerrar = new BotonAccion("Cerrar", BotonAccion.Variante.PRINCIPAL);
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
        tabla.setRowHeight(32);
        tabla.setFont(Tema.NORMAL);
        tabla.setForeground(Tema.TINTA);
        tabla.setBackground(Tema.PANEL);
        tabla.setSelectionBackground(Tema.ACENTO_CLARO);
        tabla.setSelectionForeground(Tema.TINTA);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(Tema.BORDE);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.getTableHeader().setFont(Tema.NEGRITA);
        tabla.getTableHeader().setBackground(Tema.REVERSO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setBorder(BorderFactory.createEmptyBorder(7, 4, 7, 4));
        tabla.setFillsViewportHeight(true);
        tabla.setShowGrid(false);
        for (int c = 0; c < columnas.length; c++) {
            tabla.getColumnModel().getColumn(c).setCellRenderer(new CeldaRanking(c != 1));
        }
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);

        String detalle = ranking.length == 0
                ? "Aún no hay partidas ganadas en este nivel."
                : "Jugadores registrados: " + repositorio.cantidad(nivel) + "  ·  altura del árbol (ABB): "
                        + repositorio.alturaArbol(nivel);
        JLabel pie = new JLabel(detalle);
        pie.setFont(Tema.PEQUENA);
        pie.setForeground(Tema.TINTA_SUAVE);
        pie.setBorder(BorderFactory.createEmptyBorder(9, 4, 2, 0));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Tema.PANEL);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private static final class CeldaRanking extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final boolean centrada;

        private CeldaRanking(boolean centrada) {
            this.centrada = centrada;
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            setHorizontalAlignment(centrada ? SwingConstants.CENTER : SwingConstants.LEFT);
            setForeground(Tema.TINTA);
            setBackground(selected ? Tema.ACENTO_CLARO : (row % 2 == 0 ? Tema.PANEL : Tema.FONDO));
            return this;
        }
    }
}
