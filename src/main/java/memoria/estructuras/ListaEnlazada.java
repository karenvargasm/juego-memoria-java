package memoria.estructuras;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista simplemente enlazada con referencia a la cola.
 *
 * <p><b>Uso en el juego:</b> historial de movimientos de la partida, registro
 * de las cartas ya vistas por los jugadores y resultados de recorridos del
 * árbol binario de búsqueda.</p>
 *
 * <p><b>Complejidad:</b> agregar al final/inicio O(1); obtener por índice y
 * buscar O(n); recorrido con iterador O(n). Espacio O(n).</p>
 *
 * @param <T> tipo de los elementos
 */
public class ListaEnlazada<T> implements Iterable<T> {

    private static final class Nodo<T> {
        private final T dato;
        private Nodo<T> siguiente;

        private Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamano;

    /** Agrega al final de la lista. O(1) gracias a la referencia a la cola. */
    public void agregar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cola == null) {
            cabeza = nuevo;
        } else {
            cola.siguiente = nuevo;
        }
        cola = nuevo;
        tamano++;
    }

    /** Agrega al inicio de la lista. O(1). */
    public void agregarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
        if (cola == null) {
            cola = nuevo;
        }
        tamano++;
    }

    /**
     * Devuelve el elemento en la posición dada (base 0). O(n).
     *
     * @throws IndexOutOfBoundsException si el índice no es válido
     */
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException(
                    "Índice " + indice + " fuera de rango [0, " + tamano + ")");
        }
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    /** Último elemento de la lista. O(1). */
    public T ultimo() {
        if (cola == null) {
            throw new EstructuraVaciaException("La lista está vacía");
        }
        return cola.dato;
    }

    /** Indica si existe un elemento igual (según {@code equals}). O(n). */
    public boolean contiene(T dato) {
        for (T elemento : this) {
            if (elemento == null ? dato == null : elemento.equals(dato)) {
                return true;
            }
        }
        return false;
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    /** Elimina todos los elementos. O(1). */
    public void limpiar() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    /**
     * Copia los elementos a un arreglo (para poder ordenarlos, por ejemplo).
     * Si {@code destino} es demasiado pequeño se crea uno nuevo del mismo
     * tipo. O(n).
     */
    public T[] aArreglo(T[] destino) {
        T[] resultado = destino.length >= tamano ? destino : Arrays.copyOf(destino, tamano);
        int i = 0;
        for (T elemento : this) {
            resultado[i++] = elemento;
        }
        if (resultado.length > tamano) {
            resultado[tamano] = null;
        }
        return resultado;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = cabeza;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.dato;
                actual = actual.siguiente;
                return dato;
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Nodo<T> n = cabeza; n != null; n = n.siguiente) {
            sb.append(n.dato);
            if (n.siguiente != null) {
                sb.append(" -> ");
            }
        }
        return sb.append(']').toString();
    }
}
