package memoria.estructuras;

/**
 * Árbol binario de búsqueda (ABB) que asocia una clave comparable con un
 * valor. Para cada nodo, las claves del subárbol izquierdo son menores y las
 * del derecho mayores. No admite claves repetidas: insertar una clave
 * existente reemplaza su valor.
 *
 * <p><b>Uso en el juego:</b> almacena las puntuaciones de los jugadores
 * (clave = nombre del jugador) para consultar o actualizar el mejor registro
 * de un jugador sin recorrer toda la colección.</p>
 *
 * <p>Todas las operaciones principales se implementan de forma
 * <b>recursiva</b>.</p>
 *
 * <p><b>Complejidad:</b> insertar y buscar O(h), donde h es la altura; O(log n)
 * en promedio y O(n) en el peor caso (árbol degenerado, por ejemplo al
 * insertar claves ya ordenadas). Recorrido en orden O(n). Espacio O(n) y
 * pila de recursión O(h).</p>
 *
 * @param <K> tipo de la clave (comparable)
 * @param <V> tipo del valor
 */
public class ArbolBinarioBusqueda<K extends Comparable<? super K>, V> {

    private static final class Nodo<K, V> {
        private final K clave;
        private V valor;
        private Nodo<K, V> izquierdo;
        private Nodo<K, V> derecho;

        private Nodo(K clave, V valor) {
            this.clave = clave;
            this.valor = valor;
        }
    }

    private Nodo<K, V> raiz;
    private int tamano;

    /**
     * Inserta o reemplaza el valor asociado a la clave.
     *
     * @return el valor anterior, o {@code null} si la clave era nueva
     * @throws IllegalArgumentException si la clave es nula
     */
    public V insertar(K clave, V valor) {
        validarClave(clave);
        V anterior = buscar(clave);
        raiz = insertar(raiz, clave, valor);
        return anterior;
    }

    /** Caso base: posición vacía. Caso recursivo: descender por el subárbol. */
    private Nodo<K, V> insertar(Nodo<K, V> nodo, K clave, V valor) {
        if (nodo == null) {
            tamano++;
            return new Nodo<>(clave, valor);
        }
        int cmp = clave.compareTo(nodo.clave);
        if (cmp < 0) {
            nodo.izquierdo = insertar(nodo.izquierdo, clave, valor);
        } else if (cmp > 0) {
            nodo.derecho = insertar(nodo.derecho, clave, valor);
        } else {
            nodo.valor = valor;
        }
        return nodo;
    }

    /**
     * Busca el valor asociado a una clave.
     *
     * @return el valor, o {@code null} si la clave no existe
     */
    public V buscar(K clave) {
        validarClave(clave);
        return buscar(raiz, clave);
    }

    private V buscar(Nodo<K, V> nodo, K clave) {
        if (nodo == null) {
            return null;
        }
        int cmp = clave.compareTo(nodo.clave);
        if (cmp == 0) {
            return nodo.valor;
        }
        return cmp < 0 ? buscar(nodo.izquierdo, clave) : buscar(nodo.derecho, clave);
    }

    public boolean contiene(K clave) {
        return buscar(clave) != null;
    }

    /**
     * Recorrido en orden (izquierdo, raíz, derecho): devuelve los valores
     * ordenados por clave ascendente. O(n).
     */
    public ListaEnlazada<V> enOrden() {
        ListaEnlazada<V> resultado = new ListaEnlazada<>();
        enOrden(raiz, resultado);
        return resultado;
    }

    private void enOrden(Nodo<K, V> nodo, ListaEnlazada<V> destino) {
        if (nodo == null) {
            return;
        }
        enOrden(nodo.izquierdo, destino);
        destino.agregar(nodo.valor);
        enOrden(nodo.derecho, destino);
    }

    /** Altura del árbol (0 si está vacío, 1 si sólo tiene la raíz). O(n). */
    public int altura() {
        return altura(raiz);
    }

    private int altura(Nodo<K, V> nodo) {
        if (nodo == null) {
            return 0;
        }
        return 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacio() {
        return tamano == 0;
    }

    private void validarClave(K clave) {
        if (clave == null) {
            throw new IllegalArgumentException("La clave no puede ser nula");
        }
    }
}
