package memoria.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Botón plano con estados de interacción y variantes para la interfaz. */
final class BotonAccion extends JButton {

    private static final long serialVersionUID = 1L;

    enum Variante {
        PRINCIPAL,
        SECUNDARIA,
        CABECERA
    }

    private final Variante variante;

    BotonAccion(String texto, Variante variante) {
        super(texto);
        this.variante = variante;
        setFont(Tema.NEGRITA);
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(colorTexto());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int altoSombra = getModel().isPressed() ? 0 : 2;
        RoundRectangle2D forma = new RoundRectangle2D.Double(1, 1 + altoSombra,
                getWidth() - 3, getHeight() - 4 - altoSombra, 16, 16);
        Color fondo = colorFondo();
        if (!isEnabled()) {
            fondo = Variante.CABECERA.equals(variante) ? new Color(255, 255, 255, 24) : new Color(0xE7E6EF);
        } else if (getModel().isPressed()) {
            fondo = fondo.darker();
        } else if (getModel().isRollover()) {
            fondo = Variante.SECUNDARIA.equals(variante) ? Tema.ACENTO_CLARO : fondo.brighter();
        }

        if (altoSombra > 0) {
            g2.setColor(new Color(0, 0, 0, Variante.CABECERA.equals(variante) ? 14 : 22));
            g2.fill(new RoundRectangle2D.Double(1, 3, getWidth() - 3, getHeight() - 4, 16, 16));
        }
        g2.setColor(fondo);
        g2.fill(forma);
        if (Variante.SECUNDARIA.equals(variante) || Variante.CABECERA.equals(variante)) {
            g2.setColor(Variante.CABECERA.equals(variante) ? new Color(255, 255, 255, 42) : Tema.BORDE);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(forma);
        }

        setForeground(colorTexto());
        super.paintComponent(g2);
        if (hasFocus() && isEnabled()) {
            g2.setColor(Variante.CABECERA.equals(variante) ? Color.WHITE : Tema.ACENTO);
            g2.setStroke(new BasicStroke(1.3f));
            g2.draw(new RoundRectangle2D.Double(4, 4, getWidth() - 9, getHeight() - 9, 12, 12));
        }
        g2.dispose();
    }

    private Color colorFondo() {
        switch (variante) {
            case PRINCIPAL:
                return Tema.ACENTO;
            case CABECERA:
                return new Color(255, 255, 255, 28);
            default:
                return Tema.PANEL;
        }
    }

    private Color colorTexto() {
        return Variante.PRINCIPAL.equals(variante) || Variante.CABECERA.equals(variante)
                ? Color.WHITE
                : Tema.TINTA;
    }
}
