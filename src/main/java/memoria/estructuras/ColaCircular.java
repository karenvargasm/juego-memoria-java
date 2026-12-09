package memoria.estructuras;

/**
 * Cola circular de capacidad fija implementada sobre un arreglo.
 * Política FIFO. Los índices "dan la vuelta" con aritmética modular, por lo
 * que no se desplazan elementos al desencolar.
 *
 * <p><b>Uso en el juego:</b> control de turnos. El jugador en turno es el
 * frente de la cola; al terminar su turno se aplica {@link #rotar()}.</p>
 *
 * <p><b>Complejidad:</b> todas las operaciones son O(1). Espacio O(capacidad).</p>
 *
 * @param <T> tipo de los elementos
 */
public class ColaCircular<T> {

    private final Object[] datos;
    private int frente;
    private int tamano;

    /**
     * @param capacidad número máximo de elementos (&gt; 0)
     * @throws IllegalArgumentException si la capacidad no es positiva
     */
    public ColaCircular(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser positiva");
        }
        this.datos = new Object[capacidad];
    }

    /**
     * Encola al final. O(1).
     *
     * @throws IllegalStateException si la cola está llena
     */
    public void encolar(T dato) {
        if (estaLlena()) {
            throw new IllegalStateException("La cola está llena");
        }
        datos[(frente + tamano) % datos.length] = dato;
        tamano++;
    }

    /**
     * Desencola el primer elemento. O(1).
     *
     * @throws EstructuraVaciaException si la cola está vacía
     */
    public T desencolar() {
        T dato = frente();
        datos[frente] = null;
        frente = (frente + 1) % datos.length;
        tamano--;
        return dato;
    }

    /**
     * Devuelve el primer elemento sin quitarlo. O(1).
     *
     * @throws EstructuraVaciaException si la cola está vacía
     */
    @SuppressWarnings("unchecked")
    public T frente() {
        if (tamano == 0) {
            throw new EstructuraVaciaException("La cola está vacía");
        }
        return (T) datos[frente];
    }

    /** Mueve el elemento del frente al final y lo devuelve. O(1). */
    public T rotar() {
        T dato = desencolar();
        encolar(dato);
        return dato;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public boolean estaLlena() {
        return tamano == datos.length;
    }

    public int tamano() {
        return tamano;
    }
}
