package memoria.algoritmos;

import java.util.Random;


public final class Barajado {

    private Barajado() {
    }


    public static <T> void barajar(T[] datos, Random azar) {
        barajar(datos, datos.length - 1, azar);
    }


    private static <T> void barajar(T[] datos, int ultimo, Random azar) {
        if (ultimo <= 0) {
            return;
        }
        int j = azar.nextInt(ultimo + 1);
        T tmp = datos[ultimo];
        datos[ultimo] = datos[j];
        datos[j] = tmp;
        barajar(datos, ultimo - 1, azar);
    }
}
