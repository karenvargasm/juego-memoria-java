package memoria.estructuras;

/**
 * Pila (Stack) genérica implementada con nodos enlazados. Política LIFO:
 * el último elemento en entrar es el primero en salir.
 *
 * <p><b>Uso en el juego:</b> guarda temporalmente las cartas que el jugador
 * ha volteado en su turno (máximo 2) hasta que se evalúa si forman pareja.</p>
 *
 * <p><b>Complejidad:</b> {@code push}, {@code pop}, {@code peek} y
 * {@code estaVacia} son O(1) en tiempo. Espacio O(n).</p>
 *
 * @param <T> tipo de los elementos almacenados
 */
public class Pila<T> {

    /** Nodo inmutable de la pila. */
    private static final class Nodo<T> {
        private final T dato;
        private final Nodo<T> debajo;

        private Nodo(T dato, Nodo<T> debajo) {
            this.dato = dato;
            this.debajo = debajo;
        }
    }

    private Nodo<T> tope;
    private int tamano;

    /** Apila un elemento en el tope. O(1). */
    public void push(T dato) {
        tope = new Nodo<>(dato, tope);
        tamano++;
    }

    /**
     * Desapila y devuelve el elemento del tope. O(1).
     *
     * @throws EstructuraVaciaException si la pila está vacía
     */
    public T pop() {
        verificarNoVacia();
        T dato = tope.dato;
        tope = tope.debajo;
        tamano--;
        return dato;
    }

    /**
     * Devuelve el elemento del tope sin quitarlo. O(1).
     *
     * @throws EstructuraVaciaException si la pila está vacía
     */
    public T peek() {
        verificarNoVacia();
        return tope.dato;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }

    /** Vacía la pila. O(1). */
    public void limpiar() {
        tope = null;
        tamano = 0;
    }

    private void verificarNoVacia() {
        if (tope == null) {
            throw new EstructuraVaciaException("La pila está vacía");
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Pila[tope -> ");
        for (Nodo<T> n = tope; n != null; n = n.debajo) {
            sb.append(n.dato);
            if (n.debajo != null) {
                sb.append(", ");
            }
        }
        return sb.append(']').toString();
    }
}
