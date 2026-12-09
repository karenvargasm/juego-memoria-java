package memoria.vista;

import java.awt.Color;
import java.awt.Font;

/** Colores y tipografías compartidos por toda la interfaz. */
final class Tema {

    static final Color FONDO = new Color(0xF3EFE6);
    static final Color PANEL = Color.WHITE;
    static final Color TINTA = new Color(0x1F2937);
    static final Color TINTA_SUAVE = new Color(0x6B7280);
    static final Color ACENTO = new Color(0xE0A100);
    static final Color ACENTO_OSCURO = new Color(0x8A6400);
    static final Color REVERSO = new Color(0x2F3E75);
    static final Color REVERSO_CLARO = new Color(0x41539C);
    static final Color ACIERTO_FONDO = new Color(0xDDF2E3);
    static final Color ACIERTO_BORDE = new Color(0x2E9E5B);
    static final Color ERROR = new Color(0xB42318);
    static final Color BORDE = new Color(0xD9D2C3);

    /** Colores de los símbolos (mismo orden que {@code Simbolo.COLORES}). */
    static final Color[] COLORES_SIMBOLO = {new Color(0xE8832A), new Color(0x2F6FDE), new Color(0x8B4BC4)};

    static final Font TITULO = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    static final Font NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    static final Font NEGRITA = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    static final Font GRANDE = new Font(Font.SANS_SERIF, Font.BOLD, 26);
    static final Font PEQUENA = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private Tema() {
    }
}
