package memoria.vista;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

import memoria.modelo.Simbolo;

/** Dibuja con Java2D los símbolos de las cartas (6 formas × 3 colores). */
final class DibujoSimbolo {

    private DibujoSimbolo() {
    }

    /** Dibuja el símbolo centrado en el cuadrado de lado {@code lado} cuya esquina superior izquierda es (x, y). */
    static void dibujar(Graphics2D g2, int idSimbolo, double x, double y, double lado) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.COLORES_SIMBOLO[Simbolo.color(idSimbolo)]);
        double margen = lado * 0.12;
        double cx = x + lado / 2;
        double cy = y + lado / 2;
        double r = lado / 2 - margen;

        switch (Simbolo.forma(idSimbolo)) {
            case 0:
                g2.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
                break;
            case 1:
                g2.fill(new Rectangle2D.Double(cx - r * 0.9, cy - r * 0.9, r * 1.8, r * 1.8));
                break;
            case 2: {
                Path2D t = new Path2D.Double();
                t.moveTo(cx, cy - r);
                t.lineTo(cx + r * 1.05, cy + r * 0.85);
                t.lineTo(cx - r * 1.05, cy + r * 0.85);
                t.closePath();
                g2.fill(t);
                break;
            }
            case 3: {
                Path2D d = new Path2D.Double();
                d.moveTo(cx, cy - r);
                d.lineTo(cx + r * 0.8, cy);
                d.lineTo(cx, cy + r);
                d.lineTo(cx - r * 0.8, cy);
                d.closePath();
                g2.fill(d);
                break;
            }
            case 4: {
                Path2D s = new Path2D.Double();
                for (int i = 0; i < 10; i++) {
                    double radio = (i % 2 == 0) ? r : r * 0.45;
                    double ang = -Math.PI / 2 + i * Math.PI / 5;
                    double px = cx + radio * Math.cos(ang);
                    double py = cy + radio * Math.sin(ang);
                    if (i == 0) {
                        s.moveTo(px, py);
                    } else {
                        s.lineTo(px, py);
                    }
                }
                s.closePath();
                g2.fill(s);
                break;
            }
            default: {
                Path2D h = new Path2D.Double();
                h.moveTo(cx, cy + r);
                h.curveTo(cx - r * 1.5, cy + r * 0.1, cx - r * 0.9, cy - r * 1.0, cx, cy - r * 0.35);
                h.curveTo(cx + r * 0.9, cy - r * 1.0, cx + r * 1.5, cy + r * 0.1, cx, cy + r);
                h.closePath();
                g2.fill(h);
                break;
            }
        }
        g2.setStroke(new BasicStroke(1f));
    }
}
