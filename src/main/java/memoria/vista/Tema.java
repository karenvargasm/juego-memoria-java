package memoria.vista;

import java.awt.Color;
import java.awt.Font;

/** Colores y tipografías compartidos por toda la interfaz. */
final class Tema {

    static final Color FONDO = new Color(0xF5F5FA);
    static final Color PANEL = Color.WHITE;
    static final Color TINTA = new Color(0x25243D);
    static final Color TINTA_SUAVE = new Color(0x77768E);
    static final Color ACENTO = new Color(0x7867D8);
    static final Color ACENTO_CLARO = new Color(0xEEEAFE);
    static final Color ACENTO_OSCURO = new Color(0x5749B0);
    static final Color CALIDO = new Color(0xF3A879);
    static final Color REVERSO = new Color(0x38365F);
    static final Color REVERSO_CLARO = new Color(0x504B83);
    static final Color ACIERTO_FONDO = new Color(0xE4F5EE);
    static final Color ACIERTO_BORDE = new Color(0x49A987);
    static final Color ERROR = new Color(0xC84F68);
    static final Color BORDE = new Color(0xE4E3ED);
    static final Color TARJETA_FONDO = new Color(0xFAF9FF);
    static final Color PISTA_FONDO = new Color(0xFFF0E1);
    static final Color SOMBRA = new Color(0x29264D);

    /** Colores de los símbolos (mismo orden que {@code Simbolo.COLORES}). */
    static final Color[] COLORES_SIMBOLO = {new Color(0xE98958), new Color(0x5279D8), new Color(0x9270CC)};

    static final Font TITULO = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    static final Font NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    static final Font NEGRITA = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    static final Font GRANDE = new Font(Font.SANS_SERIF, Font.BOLD, 30);
    static final Font PEQUENA = new Font(Font.SANS_SERIF, Font.PLAIN, 11);

    private Tema() {
    }
}
