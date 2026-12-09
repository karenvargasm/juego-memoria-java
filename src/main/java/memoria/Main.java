package memoria;

import java.util.Random;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import memoria.controlador.JuegoController;
import memoria.persistencia.RepositorioPuntuaciones;

/** Punto de entrada de la aplicación. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Si no se puede aplicar el aspecto, se usa el predeterminado.
        }
        SwingUtilities.invokeLater(() -> {
            RepositorioPuntuaciones repositorio = new RepositorioPuntuaciones(JuegoController.ARCHIVO_PUNTUACIONES);
            new JuegoController(repositorio, new Random()).iniciar(true);
        });
    }
}
