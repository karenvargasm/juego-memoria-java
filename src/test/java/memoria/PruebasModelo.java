package memoria;

import static memoria.EjecutarPruebas.prueba;
import static memoria.Verificar.igual;
import static memoria.Verificar.lanza;
import static memoria.Verificar.verdadero;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import memoria.modelo.Carta;
import memoria.modelo.EstadoPartida;
import memoria.modelo.Jugador;
import memoria.modelo.MovimientoInvalidoException;
import memoria.modelo.Nivel;
import memoria.modelo.PartidaMemoria;
import memoria.modelo.Puntuacion;
import memoria.modelo.ResultadoJugada;
import memoria.modelo.Simbolo;
import memoria.modelo.Tablero;

final class PruebasModelo {

    private PruebasModelo() {
    }

    /**
     * Mazo fijo 3x4 (nivel FÁCIL). Parejas por posición (fila,columna):
     * s0:(0,0)(1,2)  s1:(0,1)(1,3)  s2:(0,2)(2,0)  s3:(0,3)(2,1)  s4:(1,0)(2,2)  s5:(1,1)(2,3)
     */
    private static final Integer[] MAZO = {0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5};
    private static final int[][] PAREJAS = {
        {0, 0, 1, 2}, {0, 1, 1, 3}, {0, 2, 2, 0}, {0, 3, 2, 1}, {1, 0, 2, 2}, {1, 1, 2, 3}
    };

    private static PartidaMemoria partida(String... nombres) {
        return new PartidaMemoria(Nivel.FACIL, Arrays.asList(nombres), Tablero.desdeMazo(3, 4, MAZO));
    }

    private static void jugarPareja(PartidaMemoria p, int[] pos) throws MovimientoInvalidoException {
        igual(ResultadoJugada.PRIMERA_CARTA, p.voltear(pos[0], pos[1]));
        igual(ResultadoJugada.PAREJA_ENCONTRADA, p.voltear(pos[2], pos[3]));
    }

    static void ejecutar() {
        prueba("Nivel: la cantidad de parejas es cartas/2 y los tamaños son los esperados", () -> {
            igual(6, Nivel.FACIL.pares());
            igual(8, Nivel.MEDIO.pares());
            igual(12, Nivel.DIFICIL.pares());
            verdadero(Nivel.DIFICIL.pares() <= Simbolo.TOTAL, "debe haber símbolos suficientes");
        });
        prueba("Simbolo: 18 símbolos distintos con nombre", () -> {
            java.util.Set<String> nombres = new java.util.HashSet<>();
            for (int i = 0; i < Simbolo.TOTAL; i++) {
                nombres.add(Simbolo.nombre(i));
            }
            igual(18, nombres.size());
            lanza(IllegalArgumentException.class, () -> Simbolo.nombre(18));
            lanza(IllegalArgumentException.class, () -> Simbolo.nombre(-1));
        });
        prueba("Jugador: validación de nombres", () -> {
            igual("Ana", Jugador.validarNombre("  Ana  "));
            lanza(IllegalArgumentException.class, () -> Jugador.validarNombre(""));
            lanza(IllegalArgumentException.class, () -> Jugador.validarNombre("   "));
            lanza(IllegalArgumentException.class, () -> Jugador.validarNombre(null));
            lanza(IllegalArgumentException.class, () -> Jugador.validarNombre("a;b"));
            lanza(IllegalArgumentException.class, () -> Jugador.validarNombre("x".repeat(16)));
        });
        prueba("Tablero.generar: cada símbolo aparece exactamente dos veces en todos los niveles", () -> {
            for (Nivel nivel : Nivel.values()) {
                for (int semilla = 0; semilla < 5; semilla++) {
                    Tablero t = Tablero.generar(nivel, new Random(semilla));
                    igual(nivel.filas(), t.filas());
                    igual(nivel.columnas(), t.columnas());
                    int[] veces = new int[Simbolo.TOTAL];
                    for (int f = 0; f < t.filas(); f++) {
                        for (int c = 0; c < t.columnas(); c++) {
                            veces[t.obtener(f, c).idSimbolo()]++;
                        }
                    }
                    int distintos = 0;
                    for (int v : veces) {
                        verdadero(v == 0 || v == 2, "cada símbolo debe aparecer 0 o 2 veces");
                        if (v == 2) {
                            distintos++;
                        }
                    }
                    igual(nivel.pares(), distintos);
                }
            }
        });
        prueba("Tablero: posición fuera de rango y mazo inválido", () -> {
            Tablero t = Tablero.desdeMazo(3, 4, MAZO);
            lanza(IllegalArgumentException.class, () -> t.obtener(3, 0));
            lanza(IllegalArgumentException.class, () -> t.obtener(0, -1));
            lanza(IllegalArgumentException.class, () -> Tablero.desdeMazo(3, 4, new Integer[] {0, 0}));
        });

        prueba("Partida: acertar una pareja deja las cartas descubiertas y conserva el turno", () -> {
            PartidaMemoria p = partida("Ana", "Luis");
            jugarPareja(p, PAREJAS[0]);
            igual(1, p.paresEncontrados());
            igual("Ana", p.jugadorActual().nombre());
            verdadero(p.tablero().obtener(0, 0).estaEmparejada(), "debería estar emparejada");
            igual(1, p.jugadores()[0].pares());
            igual(1, p.jugadores()[0].intentos());
            igual(EstadoPartida.EN_CURSO, p.estado());
        });
        prueba("Partida: fallar espera, oculta las cartas y pasa el turno (cola circular)", () -> {
            PartidaMemoria p = partida("Ana", "Luis");
            p.voltear(0, 0);
            igual(ResultadoJugada.SIN_PAREJA, p.voltear(0, 1));
            igual(EstadoPartida.ESPERANDO_OCULTAR, p.estado());
            verdadero(p.tablero().obtener(0, 1).estaVolteada(), "debe seguir a la vista hasta ocultarse");
            p.ocultarSeleccion();
            igual(EstadoPartida.EN_CURSO, p.estado());
            verdadero(!p.tablero().obtener(0, 0).estaVolteada(), "debe ocultarse");
            verdadero(!p.tablero().obtener(0, 1).estaVolteada(), "debe ocultarse");
            igual("Luis", p.jugadorActual().nombre());
            // vuelve a Ana tras el siguiente fallo de Luis
            p.voltear(0, 0);
            p.voltear(0, 1);
            p.ocultarSeleccion();
            igual("Ana", p.jugadorActual().nombre());
        });
        prueba("Partida: movimientos no permitidos lanzan MovimientoInvalidoException", () -> {
            PartidaMemoria p = partida("Ana");
            p.voltear(0, 0);
            lanza(MovimientoInvalidoException.class, () -> p.voltear(0, 0)); // ya volteada
            p.voltear(0, 1); // fallo
            lanza(MovimientoInvalidoException.class, () -> p.voltear(2, 3)); // esperando ocultar
            p.ocultarSeleccion();
            jugarPareja(p, PAREJAS[0]);
            lanza(MovimientoInvalidoException.class, () -> p.voltear(0, 0)); // ya emparejada
            lanza(IllegalArgumentException.class, () -> p.voltear(9, 9)); // fuera del tablero
        });
        prueba("Partida: ocultarSeleccion sin cartas pendientes no cambia nada", () -> {
            PartidaMemoria p = partida("Ana", "Luis");
            p.voltear(0, 0);
            p.ocultarSeleccion();
            verdadero(p.tablero().obtener(0, 0).estaVolteada(), "la primera carta debe seguir a la vista");
            igual("Ana", p.jugadorActual().nombre());
        });
        prueba("Partida: se gana al encontrar todas las parejas y genera puntuación", () -> {
            PartidaMemoria p = partida("Ana");
            for (int i = 0; i < 12; i++) {
                p.tick();
            }
            for (int[] par : PAREJAS) {
                jugarPareja(p, par);
            }
            igual(EstadoPartida.GANADA, p.estado());
            igual(6, p.paresEncontrados());
            Optional<Puntuacion> pt = p.puntuacionFinal(LocalDate.of(2026, 12, 9));
            verdadero(pt.isPresent(), "debe haber puntuación");
            igual("Ana", pt.get().jugador());
            igual(12, pt.get().segundos());
            igual(6, pt.get().intentos());
            lanza(MovimientoInvalidoException.class, () -> p.voltear(0, 0));
        });
        prueba("Partida: el tiempo se agota al llegar al límite del nivel", () -> {
            PartidaMemoria p = partida("Ana");
            for (int i = 0; i < Nivel.FACIL.segundosLimite() - 1; i++) {
                p.tick();
            }
            igual(EstadoPartida.EN_CURSO, p.estado());
            igual(1, p.segundosRestantes());
            p.tick();
            igual(EstadoPartida.TIEMPO_AGOTADO, p.estado());
            igual(0, p.segundosRestantes());
            p.tick(); // no debe pasar del límite
            igual(Nivel.FACIL.segundosLimite(), p.segundosTranscurridos());
            lanza(MovimientoInvalidoException.class, () -> p.voltear(0, 0));
            verdadero(!p.puntuacionFinal(LocalDate.now()).isPresent(), "no hay puntuación si se pierde");
        });
        prueba("Partida: el historial registra cada carta volteada en orden", () -> {
            PartidaMemoria p = partida("Ana");
            p.voltear(0, 0);
            p.voltear(0, 1);
            p.ocultarSeleccion();
            igual(2, p.historial().tamano());
            igual(1, p.historial().obtener(0).numero());
            igual(ResultadoJugada.PRIMERA_CARTA, p.historial().obtener(0).resultado());
            igual(ResultadoJugada.SIN_PAREJA, p.historial().obtener(1).resultado());
            igual(1, p.historial().obtener(1).columna());
        });
        prueba("Partida: la pista encuentra una pareja ya vista y cuesta un intento", () -> {
            PartidaMemoria p = partida("Ana");
            verdadero(!p.pista().isPresent(), "sin cartas vistas no hay pista");
            p.voltear(0, 0); // s0
            p.voltear(0, 1); // s1 (fallo)
            p.ocultarSeleccion();
            p.voltear(1, 2); // s0 de nuevo: ya se conoce la pareja
            int intentosAntes = p.jugadorActual().intentos();
            Optional<Carta[]> pista = p.pista();
            verdadero(pista.isPresent(), "debe haber pista");
            igual(0, pista.get()[0].idSimbolo() - pista.get()[1].idSimbolo());
            igual(intentosAntes + 1, p.jugadorActual().intentos());
            igual(1, p.pistasUsadas());
        });
        prueba("Partida: dos jugadores, gana quien tiene más parejas (clasificación con QuickSort)", () -> {
            PartidaMemoria p = partida("Ana", "Luis");
            for (int k = 0; k < 4; k++) {
                jugarPareja(p, PAREJAS[k]); // Ana acierta 4 y conserva el turno
            }
            p.voltear(1, 0);
            p.voltear(1, 1); // fallo de Ana
            p.ocultarSeleccion();
            igual("Luis", p.jugadorActual().nombre());
            jugarPareja(p, PAREJAS[4]);
            jugarPareja(p, PAREJAS[5]);
            igual(EstadoPartida.GANADA, p.estado());
            Jugador[] clasif = p.clasificacion();
            igual("Ana", clasif[0].nombre());
            igual(4, clasif[0].pares());
            igual("Luis", clasif[1].nombre());
            igual(1, p.ganadores().tamano());
            Puntuacion pt = p.puntuacionFinal(LocalDate.now()).get();
            igual("Ana", pt.jugador());
            igual(5, pt.intentos());
        });
        prueba("Partida: empate de parejas no genera puntuación", () -> {
            PartidaMemoria p = partida("Ana", "Luis");
            for (int k = 0; k < 3; k++) {
                jugarPareja(p, PAREJAS[k]);
            }
            p.voltear(1, 0);
            p.voltear(1, 1);
            p.ocultarSeleccion();
            for (int k = 3; k < 6; k++) {
                jugarPareja(p, PAREJAS[k]);
            }
            igual(EstadoPartida.GANADA, p.estado());
            igual(2, p.ganadores().tamano());
            verdadero(!p.puntuacionFinal(LocalDate.now()).isPresent(), "un empate no se registra");
        });
        prueba("Partida: validación de jugadores, nivel y tablero", () -> {
            Tablero t = Tablero.desdeMazo(3, 4, MAZO);
            List<String> mismo = Arrays.asList("Ana", "ana");
            lanza(IllegalArgumentException.class, () -> new PartidaMemoria(Nivel.FACIL, mismo, t));
            lanza(IllegalArgumentException.class, () -> new PartidaMemoria(Nivel.FACIL, Arrays.asList("A", "B", "C"), t));
            lanza(IllegalArgumentException.class, () -> new PartidaMemoria(Nivel.FACIL, Arrays.<String>asList(), t));
            lanza(IllegalArgumentException.class, () -> new PartidaMemoria(Nivel.FACIL, Arrays.asList(" "), t));
            lanza(IllegalArgumentException.class, () -> new PartidaMemoria(Nivel.MEDIO, Arrays.asList("Ana"), t));
            lanza(IllegalArgumentException.class, () -> new PartidaMemoria(null, Arrays.asList("Ana"), t));
        });
        prueba("Partida aleatoria: se puede completar con cualquier nivel (simulación con memoria perfecta)", () -> {
            for (Nivel nivel : Nivel.values()) {
                PartidaMemoria p = new PartidaMemoria(nivel, Arrays.asList("Bot"), new Random(11));
                Tablero t = p.tablero();
                for (int f = 0; f < t.filas(); f++) {
                    for (int c = 0; c < t.columnas(); c++) {
                        Carta a = t.obtener(f, c);
                        if (a.estaEmparejada()) {
                            continue;
                        }
                        // busca su pareja
                        for (int f2 = 0; f2 < t.filas(); f2++) {
                            for (int c2 = 0; c2 < t.columnas(); c2++) {
                                Carta b = t.obtener(f2, c2);
                                if (!b.estaEmparejada() && a.coincideCon(b) && !a.estaEmparejada()) {
                                    p.voltear(f, c);
                                    p.voltear(f2, c2);
                                }
                            }
                        }
                    }
                }
                igual(EstadoPartida.GANADA, p.estado());
                igual(nivel.pares(), p.intentosTotales());
            }
        });
    }
}
