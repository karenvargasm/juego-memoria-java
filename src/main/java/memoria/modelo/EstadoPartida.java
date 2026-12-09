package memoria.modelo;

/** Estados posibles de una partida. */
public enum EstadoPartida {
    EN_CURSO,
    /** Hay dos cartas distintas a la vista esperando a ser ocultadas. */
    ESPERANDO_OCULTAR,
    GANADA,
    TIEMPO_AGOTADO;

    public boolean haTerminado() {
        return this == GANADA || this == TIEMPO_AGOTADO;
    }
}
