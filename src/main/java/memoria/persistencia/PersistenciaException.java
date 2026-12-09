package memoria.persistencia;

/** Error al leer o escribir el archivo de puntuaciones. */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
