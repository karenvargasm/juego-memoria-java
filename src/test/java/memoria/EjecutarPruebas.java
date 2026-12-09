package memoria;

/**
 * Ejecutor de pruebas sin dependencias externas. Ejecuta todas las pruebas,
 * imprime el resultado de cada una y termina con código 1 si alguna falla.
 *
 * <pre>./ejecutar_pruebas.sh</pre>
 */
public final class EjecutarPruebas {

    private static int correctas;
    private static int fallidas;

    private EjecutarPruebas() {
    }

    interface Prueba {
        void ejecutar() throws Exception;
    }

    static void prueba(String nombre, Prueba prueba) {
        try {
            prueba.ejecutar();
            correctas++;
            System.out.println("  [OK]    " + nombre);
        } catch (Throwable t) {
            fallidas++;
            System.out.println("  [FALLO] " + nombre + " -> " + t);
        }
    }

    public static void main(String[] args) {
        System.out.println("== Estructuras de datos ==");
        PruebasEstructuras.ejecutar();
        System.out.println("== Algoritmos ==");
        PruebasAlgoritmos.ejecutar();
        System.out.println("== Modelo del juego ==");
        PruebasModelo.ejecutar();
        System.out.println("== Persistencia ==");
        PruebasPersistencia.ejecutar();
        System.out.println();
        System.out.println("Resultado: " + correctas + " correctas, " + fallidas + " fallidas");
        System.exit(fallidas == 0 ? 0 : 1);
    }
}
