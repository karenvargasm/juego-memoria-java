package memoria.modelo;


public enum EstadoPartida {
    EN_CURSO,

    ESPERANDO_OCULTAR,
    GANADA,
    TIEMPO_AGOTADO;

    public boolean haTerminado() {
        return this == GANADA || this == TIEMPO_AGOTADO;
    }
}
