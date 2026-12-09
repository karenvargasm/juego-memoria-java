package memoria.vista;

import java.util.Collections;
import java.util.List;

import memoria.modelo.Nivel;

/** Datos elegidos por el usuario en el diálogo "Nuevo juego". */
public final class ConfiguracionPartida {

    private final Nivel nivel;
    private final List<String> nombres;

    ConfiguracionPartida(Nivel nivel, List<String> nombres) {
        this.nivel = nivel;
        this.nombres = Collections.unmodifiableList(nombres);
    }

    public Nivel nivel() {
        return nivel;
    }

    public List<String> nombres() {
        return nombres;
    }
}
