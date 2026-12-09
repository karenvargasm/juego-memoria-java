package memoria.vista;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import memoria.modelo.Carta;
import memoria.modelo.Tablero;

/** Cuadrícula de botones que representa la matriz de cartas. */
final class PanelTablero extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient List<BotonCarta> botones = new ArrayList<>();

    PanelTablero(Tablero tablero, BiConsumer<Integer, Integer> alElegir) {
        super(new GridLayout(tablero.filas(), tablero.columnas(), 10, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        for (int f = 0; f < tablero.filas(); f++) {
            for (int c = 0; c < tablero.columnas(); c++) {
                BotonCarta boton = new BotonCarta(tablero.obtener(f, c));
                final int fila = f;
                final int columna = c;
                boton.addActionListener(e -> alElegir.accept(fila, columna));
                botones.add(boton);
                add(boton);
            }
        }
    }

    /** Vuelve a dibujar todas las cartas según el estado del modelo. */
    void refrescar() {
        for (BotonCarta b : botones) {
            b.refrescar();
        }
    }

    void habilitar(boolean habilitado) {
        for (BotonCarta b : botones) {
            b.setEnabled(habilitado);
        }
    }

    /** Resalta (o quita el resaltado de) las cartas indicadas. */
    void resaltar(Carta[] cartas, boolean resaltar) {
        for (BotonCarta b : botones) {
            for (Carta c : cartas) {
                if (b.carta() == c) {
                    b.setResaltada(resaltar);
                }
            }
        }
    }
}
