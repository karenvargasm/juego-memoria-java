package memoria.estructuras;


public class ColaCircular<T> {

    private final Object[] datos;
    private int frente;
    private int tamano;


    public ColaCircular(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser positiva");
        }
        this.datos = new Object[capacidad];
    }


    public void encolar(T dato) {
        if (estaLlena()) {
            throw new IllegalStateException("La cola está llena");
        }
        datos[(frente + tamano) % datos.length] = dato;
        tamano++;
    }


    public T desencolar() {
        T dato = frente();
        datos[frente] = null;
        frente = (frente + 1) % datos.length;
        tamano--;
        return dato;
    }


    @SuppressWarnings("unchecked")
    public T frente() {
        if (tamano == 0) {
            throw new EstructuraVaciaException("La cola está vacía");
        }
        return (T) datos[frente];
    }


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
