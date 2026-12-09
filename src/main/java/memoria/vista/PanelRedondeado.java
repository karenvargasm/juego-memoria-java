package memoria.vista;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

/** Superficie reutilizable para tarjetas y paneles con esquinas suaves. */
final class PanelRedondeado extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Color fondo;
    private final int radio;
    private final boolean sombra;

    PanelRedondeado(java.awt.LayoutManager layout, Color fondo, int radio, boolean sombra) {
        super(layout);
        this.fondo = fondo;
        this.radio = radio;
        this.sombra = sombra;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (sombra) {
            g2.setColor(new Color(Tema.SOMBRA.getRed(), Tema.SOMBRA.getGreen(), Tema.SOMBRA.getBlue(), 18));
            g2.fill(new RoundRectangle2D.Double(1, 3, getWidth() - 3, getHeight() - 5, radio, radio));
        }
        g2.setColor(fondo);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 3, getHeight() - 5, radio, radio));
        g2.dispose();
        super.paintComponent(g);
    }
}
