package memoria.estructuras;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;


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


    public void agregarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
        if (cola == null) {
            cola = nuevo;
        }
        tamano++;
    }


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


    public T ultimo() {
        if (cola == null) {
            throw new EstructuraVaciaException("La lista está vacía");
        }
        return cola.dato;
    }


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


    public void limpiar() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }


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
