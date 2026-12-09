package memoria.modelo;

/**
 * Registro inmutable de una carta volteada. Los movimientos se guardan en una
 * lista enlazada que forma el historial de la partida.
 */
public class Movimiento {

    private final int numero;
    private final String jugador;
    private final int fila;
    private final int columna;
    private final int idSimbolo;
    private final int segundo;
    private final ResultadoJugada resultado;

    public Movimiento(int numero, String jugador, int fila, int columna, int idSimbolo, int segundo,
                      ResultadoJugada resultado) {
        this.numero = numero;
        this.jugador = jugador;
        this.fila = fila;
        this.columna = columna;
        this.idSimbolo = idSimbolo;
        this.segundo = segundo;
        this.resultado = resultado;
    }

    public int numero() {
        return numero;
    }

    public String jugador() {
        return jugador;
    }

    public int fila() {
        return fila;
    }

    public int columna() {
        return columna;
    }

    public int idSimbolo() {
        return idSimbolo;
    }

    public int segundo() {
        return segundo;
    }

    public ResultadoJugada resultado() {
        return resultado;
    }

    @Override
    public String toString() {
        String marca;
        switch (resultado) {
            case PAREJA_ENCONTRADA:
                marca = " [OK]";
                break;
            case SIN_PAREJA:
                marca = " [X]";
                break;
            default:
                marca = "";
        }
        return String.format("#%d %s (%d,%d) %s%s", numero, jugador, fila + 1, columna + 1,
                Simbolo.nombre(idSimbolo), marca);
    }
}
