package memoria.estructuras;

/**
 * Se lanza cuando se intenta extraer o consultar un elemento de una
 * estructura de datos que no contiene elementos (por ejemplo, {@code pop()}
 * sobre una pila vacía).
 */
public class EstructuraVaciaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EstructuraVaciaException(String mensaje) {
        super(mensaje);
    }
}
