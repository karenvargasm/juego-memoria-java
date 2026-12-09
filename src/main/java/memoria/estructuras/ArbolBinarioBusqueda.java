package memoria.estructuras;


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


    public V insertar(K clave, V valor) {
        validarClave(clave);
        V anterior = buscar(clave);
        raiz = insertar(raiz, clave, valor);
        return anterior;
    }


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
