package memoria;

import static memoria.EjecutarPruebas.prueba;
import static memoria.Verificar.igual;
import static memoria.Verificar.lanza;
import static memoria.Verificar.verdadero;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;

import memoria.modelo.Nivel;
import memoria.modelo.Puntuacion;
import memoria.persistencia.PersistenciaException;
import memoria.persistencia.RepositorioPuntuaciones;

final class PruebasPersistencia {

    private static final LocalDate FECHA = LocalDate.of(2026, 12, 9);

    private PruebasPersistencia() {
    }

    private static Puntuacion p(String nombre, Nivel nivel, int seg, int intentos) {
        return new Puntuacion(nombre, nivel, seg, intentos, FECHA);
    }

    static void ejecutar() {
        prueba("Repositorio: ranking ordenado por tiempo, luego intentos, luego nombre", () -> {
            Path archivo = Files.createTempFile("ranking", ".csv");
            Files.delete(archivo);
            RepositorioPuntuaciones repo = new RepositorioPuntuaciones(archivo);
            repo.registrar(p("Carla", Nivel.MEDIO, 80, 20));
            repo.registrar(p("Ana", Nivel.MEDIO, 60, 15));
            repo.registrar(p("Beto", Nivel.MEDIO, 60, 12));
            repo.registrar(p("Dario", Nivel.MEDIO, 60, 12));
            Puntuacion[] r = repo.ranking(Nivel.MEDIO);
            igual(4, r.length);
            igual("Beto", r[0].jugador());
            igual("Dario", r[1].jugador());
            igual("Ana", r[2].jugador());
            igual("Carla", r[3].jugador());
            igual(3, repo.posicion(Nivel.MEDIO, "ana"));
            igual(-1, repo.posicion(Nivel.FACIL, "ana"));
            Files.deleteIfExists(archivo);
        });
        prueba("Repositorio: solo se conserva la mejor marca de cada jugador", () -> {
            Path archivo = Files.createTempFile("ranking", ".csv");
            Files.delete(archivo);
            RepositorioPuntuaciones repo = new RepositorioPuntuaciones(archivo);
            verdadero(repo.registrar(p("Ana", Nivel.FACIL, 50, 10)), "primer registro");
            verdadero(!repo.registrar(p("ANA", Nivel.FACIL, 70, 8)), "peor tiempo no reemplaza");
            verdadero(repo.registrar(p("ana", Nivel.FACIL, 40, 12)), "mejor tiempo reemplaza");
            igual(1, repo.cantidad(Nivel.FACIL));
            igual(40, repo.buscar(Nivel.FACIL, "Ana").segundos());
            Files.deleteIfExists(archivo);
        });
        prueba("Repositorio: guardar y volver a cargar conserva los datos", () -> {
            Path dir = Files.createTempDirectory("memoria");
            Path archivo = dir.resolve("sub").resolve("p.csv"); // el subdirectorio se crea solo
            RepositorioPuntuaciones a = new RepositorioPuntuaciones(archivo);
            a.registrar(p("Ana", Nivel.DIFICIL, 100, 30));
            a.registrar(p("Luis", Nivel.FACIL, 30, 9));
            RepositorioPuntuaciones b = new RepositorioPuntuaciones(archivo);
            igual(0, b.cargar());
            igual(1, b.ranking(Nivel.DIFICIL).length);
            igual(30, b.ranking(Nivel.FACIL)[0].segundos());
            igual(FECHA, b.ranking(Nivel.FACIL)[0].fecha());
            Files.delete(archivo);
            Files.delete(archivo.getParent());
            Files.delete(dir);
        });
        prueba("Repositorio: archivo inexistente produce ranking vacío", () -> {
            RepositorioPuntuaciones repo = new RepositorioPuntuaciones(Path.of("no-existe-" + System.nanoTime() + ".csv"));
            igual(0, repo.cargar());
            igual(0, repo.ranking(Nivel.MEDIO).length);
        });
        prueba("Repositorio: las líneas dañadas se ignoran sin detener la carga", () -> {
            Path archivo = Files.createTempFile("danado", ".csv");
            Files.write(archivo, Arrays.asList(
                    "# comentario",
                    "FACIL;Ana;40;12;2026-12-01",
                    "basura sin formato",
                    "MEDIO;Luis;abc;5;2026-12-01",
                    "INEXISTENTE;Eva;10;5;2026-12-01",
                    "FACIL;Beto;50;9;fecha-mala",
                    "FACIL;;50;9;2026-12-01",
                    "",
                    "FACIL;Carla;45;8;2026-12-02"), StandardCharsets.UTF_8);
            RepositorioPuntuaciones repo = new RepositorioPuntuaciones(archivo);
            igual(5, repo.cargar());
            igual(2, repo.ranking(Nivel.FACIL).length);
            igual("Ana", repo.ranking(Nivel.FACIL)[0].jugador());
            Files.delete(archivo);
        });
        prueba("Repositorio: un error de escritura lanza PersistenciaException", () -> {
            Path archivoComoDirectorio = Files.createTempFile("bloqueo", ".txt");
            RepositorioPuntuaciones repo = new RepositorioPuntuaciones(archivoComoDirectorio.resolve("p.csv"));
            lanza(PersistenciaException.class, () -> repo.registrar(p("Ana", Nivel.FACIL, 10, 5)));
            Files.delete(archivoComoDirectorio);
        });
        prueba("Puntuacion: validaciones y formato de tiempo", () -> {
            lanza(IllegalArgumentException.class, () -> new Puntuacion("Ana", Nivel.FACIL, -1, 3, FECHA));
            lanza(IllegalArgumentException.class, () -> new Puntuacion("Ana", Nivel.FACIL, 1, -3, FECHA));
            lanza(IllegalArgumentException.class, () -> new Puntuacion("", Nivel.FACIL, 1, 3, FECHA));
            lanza(IllegalArgumentException.class, () -> new Puntuacion("Ana", null, 1, 3, FECHA));
            igual("01:05", Puntuacion.formatearTiempo(65));
            verdadero(p("A", Nivel.FACIL, 10, 5).mejorQue(p("B", Nivel.FACIL, 11, 1)), "menos tiempo es mejor");
        });
    }
}
