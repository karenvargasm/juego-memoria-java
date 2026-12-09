package memoria;

import static memoria.EjecutarPruebas.prueba;
import static memoria.Verificar.igual;
import static memoria.Verificar.lanza;
import static memoria.Verificar.verdadero;

import java.util.Iterator;

import memoria.estructuras.ArbolBinarioBusqueda;
import memoria.estructuras.ColaCircular;
import memoria.estructuras.EstructuraVaciaException;
import memoria.estructuras.ListaEnlazada;
import memoria.estructuras.Pila;

final class PruebasEstructuras {

    private PruebasEstructuras() {
    }

    static void ejecutar() {
        // ---- Pila ----
        prueba("Pila: respeta el orden LIFO", () -> {
            Pila<Integer> p = new Pila<>();
            p.push(1);
            p.push(2);
            p.push(3);
            igual(3, p.tamano());
            igual(3, p.peek());
            igual(3, p.pop());
            igual(2, p.pop());
            igual(1, p.pop());
            verdadero(p.estaVacia(), "debería quedar vacía");
        });
        prueba("Pila: pop y peek sobre pila vacía lanzan excepción", () -> {
            Pila<String> p = new Pila<>();
            lanza(EstructuraVaciaException.class, p::pop);
            lanza(EstructuraVaciaException.class, p::peek);
        });
        prueba("Pila: limpiar la deja vacía", () -> {
            Pila<Integer> p = new Pila<>();
            p.push(1);
            p.limpiar();
            igual(0, p.tamano());
        });

        // ---- Lista enlazada ----
        prueba("ListaEnlazada: agregar, obtener y tamaño", () -> {
            ListaEnlazada<String> l = new ListaEnlazada<>();
            l.agregar("a");
            l.agregar("b");
            l.agregarAlInicio("z");
            igual(3, l.tamano());
            igual("z", l.obtener(0));
            igual("a", l.obtener(1));
            igual("b", l.obtener(2));
            igual("b", l.ultimo());
        });
        prueba("ListaEnlazada: índice fuera de rango lanza excepción", () -> {
            ListaEnlazada<Integer> l = new ListaEnlazada<>();
            l.agregar(1);
            lanza(IndexOutOfBoundsException.class, () -> l.obtener(1));
            lanza(IndexOutOfBoundsException.class, () -> l.obtener(-1));
            lanza(EstructuraVaciaException.class, () -> new ListaEnlazada<Integer>().ultimo());
        });
        prueba("ListaEnlazada: iterador, contiene y aArreglo", () -> {
            ListaEnlazada<Integer> l = new ListaEnlazada<>();
            for (int i = 0; i < 5; i++) {
                l.agregar(i * 10);
            }
            verdadero(l.contiene(30), "debería contener 30");
            verdadero(!l.contiene(31), "no debería contener 31");
            Iterator<Integer> it = l.iterator();
            int suma = 0;
            while (it.hasNext()) {
                suma += it.next();
            }
            igual(100, suma);
            Integer[] arr = l.aArreglo(new Integer[0]);
            igual(5, arr.length);
            igual(40, arr[4]);
        });
        prueba("ListaEnlazada: limpiar", () -> {
            ListaEnlazada<Integer> l = new ListaEnlazada<>();
            l.agregar(1);
            l.limpiar();
            verdadero(l.estaVacia(), "debería estar vacía");
            l.agregar(7);
            igual(7, l.obtener(0));
        });

        // ---- Cola circular ----
        prueba("ColaCircular: orden FIFO", () -> {
            ColaCircular<String> c = new ColaCircular<>(3);
            c.encolar("a");
            c.encolar("b");
            igual("a", c.frente());
            igual("a", c.desencolar());
            igual("b", c.desencolar());
            verdadero(c.estaVacia(), "debería estar vacía");
        });
        prueba("ColaCircular: reutiliza el arreglo (vuelta circular)", () -> {
            ColaCircular<Integer> c = new ColaCircular<>(3);
            for (int ronda = 0; ronda < 10; ronda++) {
                c.encolar(ronda);
                c.encolar(ronda + 100);
                igual(ronda, c.desencolar());
                igual(ronda + 100, c.desencolar());
            }
        });
        prueba("ColaCircular: rotar mueve el frente al final", () -> {
            ColaCircular<String> c = new ColaCircular<>(2);
            c.encolar("A");
            c.encolar("B");
            igual("A", c.rotar());
            igual("B", c.frente());
            c.rotar();
            igual("A", c.frente());
        });
        prueba("ColaCircular: llena, vacía y capacidad inválida", () -> {
            ColaCircular<Integer> c = new ColaCircular<>(1);
            c.encolar(1);
            lanza(IllegalStateException.class, () -> c.encolar(2));
            c.desencolar();
            lanza(EstructuraVaciaException.class, c::desencolar);
            lanza(EstructuraVaciaException.class, c::frente);
            lanza(IllegalArgumentException.class, () -> new ColaCircular<Integer>(0));
        });

        // ---- Árbol binario de búsqueda ----
        prueba("ABB: insertar y buscar", () -> {
            ArbolBinarioBusqueda<String, Integer> a = new ArbolBinarioBusqueda<>();
            igual(null, a.insertar("m", 1));
            a.insertar("c", 2);
            a.insertar("x", 3);
            igual(3, a.tamano());
            igual(2, a.buscar("c"));
            igual(null, a.buscar("zz"));
            verdadero(a.contiene("x"), "debería contener x");
        });
        prueba("ABB: reemplaza el valor de una clave existente", () -> {
            ArbolBinarioBusqueda<String, Integer> a = new ArbolBinarioBusqueda<>();
            a.insertar("k", 1);
            igual(1, a.insertar("k", 2));
            igual(1, a.tamano());
            igual(2, a.buscar("k"));
        });
        prueba("ABB: el recorrido en orden devuelve las claves ordenadas", () -> {
            ArbolBinarioBusqueda<Integer, Integer> a = new ArbolBinarioBusqueda<>();
            int[] claves = {50, 30, 70, 20, 40, 60, 80, 35};
            for (int k : claves) {
                a.insertar(k, k);
            }
            StringBuilder sb = new StringBuilder();
            for (int v : a.enOrden()) {
                sb.append(v).append(' ');
            }
            igual("20 30 35 40 50 60 70 80 ", sb.toString());
        });
        prueba("ABB: altura (balanceado vs degenerado)", () -> {
            ArbolBinarioBusqueda<Integer, Integer> a = new ArbolBinarioBusqueda<>();
            igual(0, a.altura());
            for (int k : new int[] {4, 2, 6, 1, 3, 5, 7}) {
                a.insertar(k, k);
            }
            igual(3, a.altura());
            ArbolBinarioBusqueda<Integer, Integer> lista = new ArbolBinarioBusqueda<>();
            for (int k = 1; k <= 10; k++) {
                lista.insertar(k, k);
            }
            igual(10, lista.altura()); // peor caso: claves ya ordenadas
        });
        prueba("ABB: clave nula lanza excepción", () -> {
            ArbolBinarioBusqueda<String, Integer> a = new ArbolBinarioBusqueda<>();
            lanza(IllegalArgumentException.class, () -> a.insertar(null, 1));
            lanza(IllegalArgumentException.class, () -> a.buscar(null));
        });
    }
}
