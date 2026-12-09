package memoria.modelo;

/** Se lanza cuando el jugador intenta una acción no permitida (carta ya volteada, partida terminada, etc.). */
public class MovimientoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    public MovimientoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
