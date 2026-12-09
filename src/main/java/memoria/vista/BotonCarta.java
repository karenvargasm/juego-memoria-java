package memoria.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;
import javax.swing.Timer;

import memoria.modelo.Carta;

/** Botón que representa una carta: reverso, cara visible o pareja encontrada. */
final class BotonCarta extends JButton {

    private static final long serialVersionUID = 1L;
    private static final int DURACION_VUELTA_MS = 260;

    private final transient Carta carta;
    private final Timer animador;
    private boolean resaltada;
    private boolean caraMostrada;
    private boolean destinoCara;
    private long inicioAnimacion;

    BotonCarta(Carta carta) {
        this.carta = carta;
        this.caraMostrada = estaVisible(carta);
        this.destinoCara = caraMostrada;
        this.animador = new Timer(15, e -> avanzarAnimacion());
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
        refrescar();
    }

    void refrescar() {
        boolean nuevoDestino = estaVisible(carta) || resaltada;
        if (nuevoDestino != destinoCara) {
            if (animador.isRunning()) {
                caraMostrada = caraEnInstante(System.nanoTime());
                animador.stop();
            }
            destinoCara = nuevoDestino;
            inicioAnimacion = System.nanoTime();
            animador.start();
        } else {
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        double progreso = progresoAnimacion(System.nanoTime());
        boolean mostrarCara = caraEnInstante(System.nanoTime());
        double escala = animador.isRunning()
                ? Math.max(0.035, Math.abs(Math.cos(Math.PI * progreso)))
                : 1.0;
        g2.translate(w / 2.0, 0);
        g2.scale(escala, 1);
        g2.translate(-w / 2.0, 0);
        RoundRectangle2D.Double sombra = new RoundRectangle2D.Double(3, 5, w - 6, h - 6, 20, 20);
        RoundRectangle2D.Double forma = new RoundRectangle2D.Double(2, 2, w - 5, h - 7, 20, 20);

        g2.setColor(new Color(Tema.SOMBRA.getRed(), Tema.SOMBRA.getGreen(), Tema.SOMBRA.getBlue(), 24));
        g2.fill(sombra);

        Color borde;
        if (carta.estaEmparejada()) {
            g2.setColor(Tema.ACIERTO_FONDO);
            g2.fill(forma);
            borde = Tema.ACIERTO_BORDE;
        } else if (mostrarCara) {
            g2.setColor(resaltada && !estaVisible(carta) ? Tema.PISTA_FONDO : Tema.TARJETA_FONDO);
            g2.fill(forma);
            borde = resaltada ? Tema.CALIDO : Tema.ACENTO;
        } else {
            g2.setColor(getModel().isRollover() && isEnabled() ? Tema.REVERSO_CLARO : Tema.REVERSO);
            g2.fill(forma);
            borde = Tema.REVERSO;
        }
        if (resaltada) {
            borde = Tema.CALIDO;
        }
        g2.setColor(borde);
        g2.setStroke(new BasicStroke(resaltada ? 4f : 1.6f));
        g2.draw(forma);

        double lado = Math.min(w, h) * 0.62;
        if (mostrarCara) {
            DibujoSimbolo.dibujar(g2, carta.idSimbolo(), (w - lado) / 2, (h - lado) / 2, lado);
        } else {
            pintarReverso(g2, w, h);
        }
        if (resaltada && mostrarCara) {
            pintarEtiquetaPista(g2);
        }
        if (hasFocus() && isEnabled()) {
            g2.setColor(Tema.CALIDO);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[] {4f, 3f}, 0f));
            g2.draw(new RoundRectangle2D.Double(7, 7, w - 15, h - 15, 14, 14));
        }
        g2.dispose();
    }

    private void pintarReverso(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(255, 255, 255, 24));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(new RoundRectangle2D.Double(w * 0.13, h * 0.13, w * 0.74, h * 0.74, 16, 16));
        g2.setColor(new Color(255, 255, 255, 35));
        g2.draw(new RoundRectangle2D.Double(w * 0.19, h * 0.19, w * 0.62, h * 0.62, 13, 13));
        g2.setColor(new Color(255, 255, 255, 205));
        g2.setFont(Tema.GRANDE.deriveFont((float) (Math.min(w, h) * 0.34)));
        String texto = "✦";
        int tw = g2.getFontMetrics().stringWidth(texto);
        g2.drawString(texto, (w - tw) / 2, h / 2 + g2.getFontMetrics().getAscent() / 3);
    }

    private void pintarEtiquetaPista(Graphics2D g2) {
        g2.setFont(Tema.PEQUENA.deriveFont(Font.BOLD, 9f));
        int ancho = g2.getFontMetrics().stringWidth("PISTA") + 12;
        RoundRectangle2D etiqueta = new RoundRectangle2D.Double(10, 9, ancho, 18, 10, 10);
        g2.setColor(Tema.CALIDO);
        g2.fill(etiqueta);
        g2.setColor(Tema.TINTA);
        g2.drawString("PISTA", 16, 22);
    }

    private void avanzarAnimacion() {
        if (progresoAnimacion(System.nanoTime()) >= 1.0) {
            caraMostrada = destinoCara;
            animador.stop();
        }
        repaint();
    }

    private boolean caraEnInstante(long ahora) {
        return !animador.isRunning() || progresoAnimacion(ahora) < 0.5
                ? caraMostrada
                : destinoCara;
    }

    private double progresoAnimacion(long ahora) {
        if (!animador.isRunning()) {
            return 1.0;
        }
        double avance = Math.min(1.0, (ahora - inicioAnimacion) / (DURACION_VUELTA_MS * 1_000_000.0));
        return avance * avance * (3.0 - 2.0 * avance);
    }

    private static boolean estaVisible(Carta carta) {
        return carta.estaVolteada() || carta.estaEmparejada();
    }
}
