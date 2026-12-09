package memoria.modelo;


public class Carta {

    private final int idSimbolo;
    private final int fila;
    private final int columna;
    private boolean volteada;
    private boolean emparejada;

    public Carta(int idSimbolo, int fila, int columna) {
        Simbolo.nombre(idSimbolo);
        this.idSimbolo = idSimbolo;
        this.fila = fila;
        this.columna = columna;
    }

    public int idSimbolo() {
        return idSimbolo;
    }

    public int fila() {
        return fila;
    }

    public int columna() {
        return columna;
    }

    public boolean estaVolteada() {
        return volteada;
    }

    public boolean estaEmparejada() {
        return emparejada;
    }

    void setVolteada(boolean volteada) {
        this.volteada = volteada;
    }

    void marcarEmparejada() {
        this.emparejada = true;
        this.volteada = true;
    }


    public boolean coincideCon(Carta otra) {
        return otra != null && otra != this && otra.idSimbolo == idSimbolo;
    }

    @Override
    public String toString() {
        return "Carta(" + fila + "," + columna + ":" + Simbolo.nombre(idSimbolo) + ")";
    }
}
