package memoria;

/** Aserciones mínimas para las pruebas (el proyecto no depende de librerías externas). */
final class Verificar {

    private Verificar() {
    }

    static void verdadero(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    static void igual(Object esperado, Object obtenido) {
        if (esperado == null ? obtenido != null : !esperado.equals(obtenido)) {
            throw new AssertionError("Se esperaba <" + esperado + "> pero se obtuvo <" + obtenido + ">");
        }
    }

    /** Verifica que la acción lance una excepción del tipo indicado. */
    static void lanza(Class<? extends Throwable> tipo, Accion accion) {
        try {
            accion.ejecutar();
        } catch (Throwable t) {
            if (tipo.isInstance(t)) {
                return;
            }
            throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " pero se lanzó " + t);
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " pero no se lanzó ninguna excepción");
    }

    interface Accion {
        void ejecutar() throws Exception;
    }
}
