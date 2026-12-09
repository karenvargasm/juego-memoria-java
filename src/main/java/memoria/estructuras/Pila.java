package memoria.estructuras;


public class Pila<T> {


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


    public void push(T dato) {
        tope = new Nodo<>(dato, tope);
        tamano++;
    }


    public T pop() {
        verificarNoVacia();
        T dato = tope.dato;
        tope = tope.debajo;
        tamano--;
        return dato;
    }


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
