package sokoban;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Persistencia binaria de las partidas.
 *
 * Cada usuario puede tener hasta tres ranuras independientes. Los archivos se
 * guardan dentro de la carpeta "partidas" del usuario y nunca se mezclan con el
 * perfil (que se guarda en perfil.bin).
 */
public final class ArchivosSokoban {
    public static final int MAX_RANURAS = 3;
    private static final String LEGADO = "partida.bin";
    private static final String PREFIJO = "partida_";
    private static final String SUFIJO = ".bin";

    private ArchivosSokoban() {
    }

    public static String nombreRanura(int ranura) {
        validarRanura(ranura);
        return PREFIJO + ranura + SUFIJO;
    }

    public static File archivo(File carpeta, int ranura) {
        return new File(carpeta, nombreRanura(ranura));
    }

    public static boolean existe(File carpeta, int ranura) {
        if (carpeta == null || ranura < 1 || ranura > MAX_RANURAS) {
            return false;
        }
        if (archivo(carpeta, ranura).isFile() || respaldo(carpeta, ranura).isFile()) {
            return true;
        }
        return ranura == 1 && new File(carpeta, LEGADO).isFile();
    }

    public static Partida cargar(File carpeta, int ranura) {
        if (carpeta == null || ranura < 1 || ranura > MAX_RANURAS) {
            return null;
        }
        Partida partida = leer(archivo(carpeta, ranura));
        if (partida == null) {
            partida = leer(respaldo(carpeta, ranura));
        }
        if (partida == null) {
            // Si el proceso se interrumpio justo antes del reemplazo atomico,
            // el temporal contiene la ultima version valida.
            File temporal = new File(carpeta, nombreRanura(ranura) + ".tmp");
            partida = leer(temporal);
            if (partida != null) {
                try {
                    guardar(carpeta, ranura, partida);
                } catch (IOException e) {
                    // Se conserva el temporal si no se puede promover.
                }
            }
        }
        if (partida == null && ranura == 1) {
            // Migracion transparente del formato antiguo de una sola partida.
            partida = leer(new File(carpeta, LEGADO));
            if (partida == null) {
                partida = leer(new File(carpeta, LEGADO + ".bak"));
            }
            if (partida != null) {
                try {
                    guardar(carpeta, 1, partida);
                } catch (IOException e) {
                    // Se conserva el archivo antiguo si no se puede migrar.
                }
            }
        }
        limpiarTemporales(carpeta);
        return partida;
    }

    /** Compatibilidad: devuelve la primera ranura ocupada. */
    public static Partida cargar(File carpeta) {
        for (int ranura = 1; ranura <= MAX_RANURAS; ranura++) {
            Partida partida = cargar(carpeta, ranura);
            if (partida != null) {
                return partida;
            }
        }
        return null;
    }

    public static void guardar(File carpeta, int ranura, Partida partida) throws IOException {
        validarRanura(ranura);
        if (partida == null) {
            throw new IllegalArgumentException("La partida no puede ser nula");
        }
        carpeta.mkdirs();
        limpiarTemporales(carpeta);
        partida.setFechaGuardado(System.currentTimeMillis());
        File destino = archivo(carpeta, ranura);
        File temporal = new File(carpeta, nombreRanura(ranura) + ".tmp");
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(temporal))) {
            salida.writeObject(partida);
        }
        if (destino.exists()) {
            Files.copy(destino.toPath(), respaldo(carpeta, ranura).toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            Files.move(temporal.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Compatibilidad: guarda en la ranura 1. */
    public static void guardar(File carpeta, Partida partida) throws IOException {
        guardar(carpeta, 1, partida);
    }

    public static void eliminar(File carpeta, int ranura) {
        validarRanura(ranura);
        archivo(carpeta, ranura).delete();
        respaldo(carpeta, ranura).delete();
        new File(carpeta, nombreRanura(ranura) + ".tmp").delete();
    }

    public static void eliminar(File carpeta) {
        for (int ranura = 1; ranura <= MAX_RANURAS; ranura++) {
            eliminar(carpeta, ranura);
        }
        new File(carpeta, LEGADO).delete();
        new File(carpeta, LEGADO + ".bak").delete();
        new File(carpeta, LEGADO + ".tmp").delete();
    }

    public static int primerSlotLibre(File carpeta) {
        for (int ranura = 1; ranura <= MAX_RANURAS; ranura++) {
            if (!existe(carpeta, ranura)) {
                return ranura;
            }
        }
        return -1;
    }

    public static int contarRanuras(File carpeta) {
        int total = 0;
        for (int ranura = 1; ranura <= MAX_RANURAS; ranura++) {
            if (existe(carpeta, ranura)) {
                total++;
            }
        }
        return total;
    }

    public static Partida[] cargarTodas(File carpeta) {
        Partida[] partidas = new Partida[MAX_RANURAS];
        for (int ranura = 1; ranura <= MAX_RANURAS; ranura++) {
            partidas[ranura - 1] = cargar(carpeta, ranura);
        }
        return partidas;
    }

    public static int contarArchivosBin(File ruta) {
        if (ruta == null || !ruta.exists()) {
            return 0;
        }
        if (ruta.isFile()) {
            return ruta.getName().endsWith(".bin") ? 1 : 0;
        }
        File[] hijos = ruta.listFiles();
        if (hijos == null) {
            return 0;
        }
        int total = 0;
        for (File hijo : hijos) {
            total += contarArchivosBin(hijo);
        }
        return total;
    }

    /**
     * Elimina respaldos temporales y carpetas de capturas antiguas. Se invoca
     * de forma recursiva para no dejar basura dentro de datos/usuarios.
     */
    public static void limpiarTemporales(File ruta) {
        if (ruta == null || !ruta.exists()) {
            return;
        }
        File[] hijos = ruta.listFiles();
        if (hijos == null) {
            return;
        }
        for (File hijo : hijos) {
            if (hijo.isDirectory()) {
                if ("captura_tmp".equalsIgnoreCase(hijo.getName())) {
                    borrarRecursivo(hijo);
                } else {
                    limpiarTemporales(hijo);
                }
            } else if (hijo.getName().endsWith(".tmp")) {
                hijo.delete();
            }
        }
    }

    private static void borrarRecursivo(File ruta) {
        File[] hijos = ruta.listFiles();
        if (hijos != null) {
            for (File hijo : hijos) {
                borrarRecursivo(hijo);
            }
        }
        ruta.delete();
    }

    private static File respaldo(File carpeta, int ranura) {
        return new File(carpeta, nombreRanura(ranura) + ".bak");
    }

    private static void validarRanura(int ranura) {
        if (ranura < 1 || ranura > MAX_RANURAS) {
            throw new IllegalArgumentException("Ranura invalida: " + ranura);
        }
    }

    private static Partida leer(File archivo) {
        if (archivo == null || !archivo.isFile()) {
            return null;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            Object objeto = entrada.readObject();
            if (objeto instanceof Partida) {
                return (Partida) objeto;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
