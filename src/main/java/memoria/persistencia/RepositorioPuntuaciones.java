package memoria.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import memoria.algoritmos.Ordenamiento;
import memoria.estructuras.ArbolBinarioBusqueda;
import memoria.estructuras.ListaEnlazada;
import memoria.modelo.Nivel;
import memoria.modelo.Puntuacion;

/**
 * Almacén de puntuaciones. Mantiene un <b>árbol binario de búsqueda por cada
 * nivel</b>, con el nombre del jugador (en minúsculas) como clave y su mejor
 * {@link Puntuacion} como valor. Así se puede consultar o actualizar el
 * récord de un jugador en O(h) sin recorrer todos los registros.
 *
 * <p>Para mostrar el ranking se recorre el árbol en orden (O(n)) y el
 * resultado se ordena por tiempo e intentos con MergeSort (O(n log n)).</p>
 *
 * <p>Los datos se guardan en un archivo de texto con formato
 * {@code NIVEL;jugador;segundos;intentos;fecha}. Las líneas dañadas se
 * ignoran y se cuentan, sin interrumpir la carga.</p>
 */
public class RepositorioPuntuaciones {

    private final Path archivo;
    private final Map<Nivel, ArbolBinarioBusqueda<String, Puntuacion>> arboles = new EnumMap<>(Nivel.class);
    private int lineasIgnoradas;

    public RepositorioPuntuaciones(Path archivo) {
        if (archivo == null) {
            throw new IllegalArgumentException("El archivo no puede ser nulo");
        }
        this.archivo = archivo;
        for (Nivel nivel : Nivel.values()) {
            arboles.put(nivel, new ArbolBinarioBusqueda<String, Puntuacion>());
        }
    }

    /**
     * Carga las puntuaciones del archivo (si no existe, el ranking queda vacío).
     *
     * @return cantidad de líneas dañadas que se ignoraron
     * @throws PersistenciaException si el archivo existe pero no puede leerse
     */
    public int cargar() throws PersistenciaException {
        for (Nivel nivel : Nivel.values()) {
            arboles.put(nivel, new ArbolBinarioBusqueda<String, Puntuacion>());
        }
        lineasIgnoradas = 0;
        if (!Files.exists(archivo)) {
            return 0;
        }
        List<String> lineas;
        try {
            lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + archivo, e);
        }
        for (String linea : lineas) {
            if (linea.trim().isEmpty() || linea.startsWith("#")) {
                continue;
            }
            Puntuacion p = interpretar(linea);
            if (p == null) {
                lineasIgnoradas++;
            } else {
                insertarSiMejora(p);
            }
        }
        return lineasIgnoradas;
    }

    /**
     * Registra una puntuación si es el primer registro del jugador en ese
     * nivel o mejora el anterior, y guarda el archivo.
     *
     * @return {@code true} si se almacenó (nuevo récord personal)
     * @throws PersistenciaException si no se pudo escribir el archivo
     */
    public boolean registrar(Puntuacion puntuacion) throws PersistenciaException {
        if (puntuacion == null) {
            throw new IllegalArgumentException("La puntuación no puede ser nula");
        }
        boolean almacenada = insertarSiMejora(puntuacion);
        if (almacenada) {
            guardar();
        }
        return almacenada;
    }

    /** Ranking de un nivel ordenado de mejor a peor (MergeSort). */
    public Puntuacion[] ranking(Nivel nivel) {
        ListaEnlazada<Puntuacion> enOrden = arboles.get(nivel).enOrden();
        Puntuacion[] arreglo = enOrden.aArreglo(new Puntuacion[0]);
        Ordenamiento.mergeSort(arreglo, Puntuacion.ORDEN_RANKING);
        return arreglo;
    }

    /** Posición (desde 1) de un jugador en el ranking del nivel, o -1 si no figura. */
    public int posicion(Nivel nivel, String jugador) {
        Puntuacion[] ranking = ranking(nivel);
        for (int i = 0; i < ranking.length; i++) {
            if (ranking[i].jugador().equalsIgnoreCase(jugador)) {
                return i + 1;
            }
        }
        return -1;
    }

    /** Mejor puntuación almacenada para el jugador en el nivel (búsqueda en el ABB), o {@code null}. */
    public Puntuacion buscar(Nivel nivel, String jugador) {
        return arboles.get(nivel).buscar(clave(jugador));
    }

    public int cantidad(Nivel nivel) {
        return arboles.get(nivel).tamano();
    }

    public int alturaArbol(Nivel nivel) {
        return arboles.get(nivel).altura();
    }

    public int lineasIgnoradas() {
        return lineasIgnoradas;
    }

    public Path archivo() {
        return archivo;
    }

    // ------------------------------------------------------------------

    private boolean insertarSiMejora(Puntuacion nueva) {
        ArbolBinarioBusqueda<String, Puntuacion> arbol = arboles.get(nueva.nivel());
        String clave = clave(nueva.jugador());
        Puntuacion actual = arbol.buscar(clave);
        if (actual == null || nueva.mejorQue(actual)) {
            arbol.insertar(clave, nueva);
            return true;
        }
        return false;
    }

    private static String clave(String jugador) {
        return jugador.trim().toLowerCase(Locale.ROOT);
    }

    private void guardar() throws PersistenciaException {
        List<String> lineas = new ArrayList<>();
        lineas.add("# nivel;jugador;segundos;intentos;fecha");
        for (Nivel nivel : Nivel.values()) {
            for (Puntuacion p : arboles.get(nivel).enOrden()) {
                lineas.add(p.nivel().name() + ";" + p.jugador() + ";" + p.segundos() + ";" + p.intentos() + ";"
                        + p.fecha());
            }
        }
        try {
            Path padre = archivo.toAbsolutePath().getParent();
            if (padre != null) {
                Files.createDirectories(padre);
            }
            // Se escribe en un temporal y luego se reemplaza para no dejar un archivo a medias.
            Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
            Files.write(temporal, lineas, StandardCharsets.UTF_8);
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar " + archivo, e);
        }
    }

    /** Convierte una línea del archivo en puntuación; devuelve {@code null} si está dañada. */
    private static Puntuacion interpretar(String linea) {
        String[] partes = linea.split(";", -1);
        if (partes.length != 5) {
            return null;
        }
        try {
            return new Puntuacion(partes[1], Nivel.valueOf(partes[0].trim()), Integer.parseInt(partes[2].trim()),
                    Integer.parseInt(partes[3].trim()), LocalDate.parse(partes[4].trim()));
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return null;
        }
    }
}
