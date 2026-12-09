package memoria.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;

import memoria.modelo.Carta;

/** Botón que representa una carta: reverso, cara visible o pareja encontrada. */
final class BotonCarta extends JButton {

    private static final long serialVersionUID = 1L;

    private final transient Carta carta;
    private boolean resaltada;

    BotonCarta(Carta carta) {
        this.carta = carta;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        getAccessibleContext().setAccessibleName("Carta fila " + (carta.fila() + 1) + " columna " + (carta.columna() + 1));
    }

    Carta carta() {
        return carta;
    }

    void setResaltada(boolean resaltada) {
        this.resaltada = resaltada;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D.Double forma = new RoundRectangle2D.Double(2, 2, w - 5, h - 5, 18, 18);

        Color borde;
        if (carta.estaEmparejada()) {
            g2.setColor(Tema.ACIERTO_FONDO);
            g2.fill(forma);
            borde = Tema.ACIERTO_BORDE;
        } else if (carta.estaVolteada()) {
            g2.setColor(Color.WHITE);
            g2.fill(forma);
            borde = Tema.ACENTO;
        } else {
            g2.setColor(getModel().isRollover() && isEnabled() ? Tema.REVERSO_CLARO : Tema.REVERSO);
            g2.fill(forma);
            borde = Tema.REVERSO.darker();
        }
        if (resaltada) {
            borde = Tema.ACENTO;
        }
        g2.setColor(borde);
        g2.setStroke(new BasicStroke(resaltada ? 5f : 2f));
        g2.draw(forma);

        double lado = Math.min(w, h) * 0.62;
        if (carta.estaVolteada() || carta.estaEmparejada()) {
            DibujoSimbolo.dibujar(g2, carta.idSimbolo(), (w - lado) / 2, (h - lado) / 2, lado);
        } else {
            // Reverso: rombo decorativo claro con un signo de interrogación.
            g2.setColor(new Color(255, 255, 255, 40));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Double(w * 0.14, h * 0.14, w * 0.72, h * 0.72, 12, 12));
            g2.setColor(new Color(255, 255, 255, 190));
            g2.setFont(Tema.GRANDE.deriveFont((float) (Math.min(w, h) * 0.42)));
            String texto = "?";
            int tw = g2.getFontMetrics().stringWidth(texto);
            g2.drawString(texto, (w - tw) / 2, h / 2 + g2.getFontMetrics().getAscent() / 2 - 4);
        }
        if (hasFocus() && isEnabled()) {
            g2.setColor(Tema.ACENTO);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {4f, 3f}, 0f));
            g2.draw(new RoundRectangle2D.Double(6, 6, w - 13, h - 13, 12, 12));
        }
        g2.dispose();
    }
}
