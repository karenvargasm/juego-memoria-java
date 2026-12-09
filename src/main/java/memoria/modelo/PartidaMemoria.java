package memoria.modelo;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import memoria.algoritmos.BusquedaRecursiva;
import memoria.algoritmos.Ordenamiento;
import memoria.estructuras.ColaCircular;
import memoria.estructuras.ListaEnlazada;
import memoria.estructuras.Pila;


public class PartidaMemoria {

    private final Nivel nivel;
    private final Tablero tablero;
    private final Jugador[] jugadores;
    private final ColaCircular<Jugador> turnos;
    private final Pila<Carta> seleccion = new Pila<>();
    private final ListaEnlazada<Movimiento> historial = new ListaEnlazada<>();
    private final ListaEnlazada<Carta> cartasVistas = new ListaEnlazada<>();

    private EstadoPartida estado = EstadoPartida.EN_CURSO;
    private int segundosTranscurridos;
    private int paresEncontrados;
    private int pistasUsadas;


    public PartidaMemoria(Nivel nivel, List<String> nombres, Random azar) {
        this(nivel, nombres, nivel == null ? null : Tablero.generar(nivel, azar));
    }


    public PartidaMemoria(Nivel nivel, List<String> nombres, Tablero tablero) {
        if (nivel == null || tablero == null) {
            throw new IllegalArgumentException("Nivel y tablero son obligatorios");
        }
        if (nombres == null || nombres.isEmpty() || nombres.size() > 2) {
            throw new IllegalArgumentException("La partida admite 1 o 2 jugadores");
        }
        if (tablero.filas() != nivel.filas() || tablero.columnas() != nivel.columnas()) {
            throw new IllegalArgumentException("El tablero no corresponde al nivel");
        }
        this.nivel = nivel;
        this.tablero = tablero;
        this.jugadores = new Jugador[nombres.size()];
        this.turnos = new ColaCircular<>(2);
        for (int i = 0; i < jugadores.length; i++) {
            jugadores[i] = new Jugador(nombres.get(i));
            for (int j = 0; j < i; j++) {
                if (jugadores[j].nombre().equalsIgnoreCase(jugadores[i].nombre())) {
                    throw new IllegalArgumentException("Los jugadores deben tener nombres distintos");
                }
            }
            turnos.encolar(jugadores[i]);
        }
    }




    public ResultadoJugada voltear(int fila, int columna) throws MovimientoInvalidoException {
        if (estado.haTerminado()) {
            throw new MovimientoInvalidoException("La partida ya terminó");
        }
        if (estado == EstadoPartida.ESPERANDO_OCULTAR) {
            throw new MovimientoInvalidoException("Espera: las cartas se están ocultando");
        }
        Carta carta = tablero.obtener(fila, columna);
        if (carta.estaEmparejada()) {
            throw new MovimientoInvalidoException("Esa pareja ya fue encontrada");
        }
        if (carta.estaVolteada()) {
            throw new MovimientoInvalidoException("Esa carta ya está volteada");
        }

        Jugador actual = turnos.frente();
        carta.setVolteada(true);
        seleccion.push(carta);
        registrarVista(carta);

        if (seleccion.tamano() == 1) {
            registrarMovimiento(actual, carta, ResultadoJugada.PRIMERA_CARTA);
            return ResultadoJugada.PRIMERA_CARTA;
        }


        actual.registrarIntento();
        Carta segunda = seleccion.pop();
        Carta primera = seleccion.pop();
        if (primera.coincideCon(segunda)) {
            primera.marcarEmparejada();
            segunda.marcarEmparejada();
            actual.sumarPar();
            paresEncontrados++;
            registrarMovimiento(actual, segunda, ResultadoJugada.PAREJA_ENCONTRADA);
            if (paresEncontrados == nivel.pares()) {
                estado = EstadoPartida.GANADA;
            }
            return ResultadoJugada.PAREJA_ENCONTRADA;
        }

        seleccion.push(primera);
        seleccion.push(segunda);
        estado = EstadoPartida.ESPERANDO_OCULTAR;
        registrarMovimiento(actual, segunda, ResultadoJugada.SIN_PAREJA);
        return ResultadoJugada.SIN_PAREJA;
    }


    public void ocultarSeleccion() {
        if (estado != EstadoPartida.ESPERANDO_OCULTAR) {
            return;
        }
        while (!seleccion.estaVacia()) {
            seleccion.pop().setVolteada(false);
        }
        turnos.rotar();
        estado = EstadoPartida.EN_CURSO;
    }


    public void tick() {
        if (estado.haTerminado()) {
            return;
        }
        segundosTranscurridos++;
        if (segundosTranscurridos >= nivel.segundosLimite()) {
            estado = EstadoPartida.TIEMPO_AGOTADO;
        }
    }


    public Optional<Carta[]> pista() {
        if (estado != EstadoPartida.EN_CURSO) {
            return Optional.empty();
        }
        ListaEnlazada<Carta> candidatas = new ListaEnlazada<>();
        for (Carta carta : cartasVistas) {
            if (!carta.estaEmparejada()) {
                candidatas.agregar(carta);
            }
        }
        Carta[] arreglo = candidatas.aArreglo(new Carta[0]);
        int[] indices = BusquedaRecursiva.buscarPareja(arreglo, Carta::coincideCon);
        if (indices == null) {
            return Optional.empty();
        }
        pistasUsadas++;
        turnos.frente().registrarIntento();
        return Optional.of(new Carta[] {arreglo[indices[0]], arreglo[indices[1]]});
    }






    public Jugador[] clasificacion() {
        Jugador[] copia = jugadores.clone();
        Ordenamiento.quickSort(copia, new Comparator<Jugador>() {
            @Override
            public int compare(Jugador a, Jugador b) {
                if (a.pares() != b.pares()) {
                    return Integer.compare(b.pares(), a.pares());
                }
                if (a.intentos() != b.intentos()) {
                    return Integer.compare(a.intentos(), b.intentos());
                }
                return a.nombre().compareToIgnoreCase(b.nombre());
            }
        });
        return copia;
    }


    public ListaEnlazada<Jugador> ganadores() {
        ListaEnlazada<Jugador> resultado = new ListaEnlazada<>();
        int maximo = clasificacion()[0].pares();
        for (Jugador jugador : jugadores) {
            if (jugador.pares() == maximo) {
                resultado.agregar(jugador);
            }
        }
        return resultado;
    }


    public Optional<Puntuacion> puntuacionFinal(LocalDate fecha) {
        if (estado != EstadoPartida.GANADA) {
            return Optional.empty();
        }
        ListaEnlazada<Jugador> ganadores = ganadores();
        if (ganadores.tamano() != 1) {
            return Optional.empty();
        }
        Jugador ganador = ganadores.obtener(0);
        return Optional.of(new Puntuacion(ganador.nombre(), nivel, segundosTranscurridos, ganador.intentos(), fecha));
    }





    public Nivel nivel() {
        return nivel;
    }

    public Tablero tablero() {
        return tablero;
    }

    public EstadoPartida estado() {
        return estado;
    }

    public Jugador jugadorActual() {
        return turnos.frente();
    }

    public Jugador[] jugadores() {
        return jugadores.clone();
    }

    public ListaEnlazada<Movimiento> historial() {
        return historial;
    }

    public int segundosTranscurridos() {
        return segundosTranscurridos;
    }

    public int segundosRestantes() {
        return Math.max(0, nivel.segundosLimite() - segundosTranscurridos);
    }

    public int paresEncontrados() {
        return paresEncontrados;
    }

    public int pistasUsadas() {
        return pistasUsadas;
    }


    public int intentosTotales() {
        int total = 0;
        for (Jugador jugador : jugadores) {
            total += jugador.intentos();
        }
        return total;
    }

    public boolean esDosJugadores() {
        return jugadores.length == 2;
    }



    private void registrarVista(Carta carta) {
        if (!cartasVistas.contiene(carta)) {
            cartasVistas.agregar(carta);
        }
    }

    private void registrarMovimiento(Jugador jugador, Carta carta, ResultadoJugada resultado) {
        historial.agregar(new Movimiento(historial.tamano() + 1, jugador.nombre(), carta.fila(), carta.columna(),
                carta.idSimbolo(), segundosTranscurridos, resultado));
    }
}
