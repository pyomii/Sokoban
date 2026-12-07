package sokoban;

import java.io.File;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Motor de audio del juego.
 *
 * Toda la reproduccion se hace en hilos demonio independientes:
 *  - hilo de musica (transiciones suaves con fundido)
 *  - hilo de efectos (cola FIFO de efectos)
 * Ninguna llamada de esta clase bloquea el hilo de la interfaz.
 */
public final class Sonido {
    public static final String[] ARCHIVOS = {
        "music_1.wav", "music_2.wav", "music_3.wav",
        "music_4.wav", "music_5.wav", "music_6.wav"
    };
    private static final String[] NOMBRES_ES = {
        "Pista 1 - Amanecer", "Pista 2 - Nexo", "Pista 3 - Bosque",
        "Pista 4 - Almacen", "Pista 5 - Bruma", "Pista 6 - Luna"
    };
    private static final String[] NOMBRES_EN = {
        "Track 1 - Sunrise", "Track 2 - Nexus", "Track 3 - Forest",
        "Track 4 - Warehouse", "Track 5 - Mist", "Track 6 - Moon"
    };

    private static final Object LOCK = new Object();
    private static final Object LOCK_EFECTOS = new Object();
    private static final Queue<String> COLA_EFECTOS = new LinkedList<>();
    private static final Map<String, URL> CACHE_AUDIO = Collections.synchronizedMap(new HashMap<>());
    private static final Set<String> AVISOS = Collections.synchronizedSet(new HashSet<>());

    private static volatile double volumenMusica = 0.7;
    private static volatile double volumenEfectos = 0.8;
    private static volatile boolean musicaActiva = true;
    private static volatile boolean efectosActivos = true;
    private static volatile boolean silenciado = false;
    private static volatile int pistaMenu = 0;
    private static volatile int pistaReproduciendo = -1;
    private static volatile int pistaSolicitada = -1;
    private static volatile boolean enNivel = false;
    private static volatile int nivelActual = 0;
    private static volatile boolean activo = true;
    private static volatile Clip clipActual;

    private static Thread hiloMusica;
    private static Thread hiloEfectos;

    private Sonido() {
    }

    /* ------------------------------------------------------------------ */
    /* Preferencias                                                        */
    /* ------------------------------------------------------------------ */

    public static void aplicar(Usuario usuario) {
        if (usuario == null) {
            return;
        }
        synchronized (LOCK) {
            volumenMusica = limitar(usuario.getVolumenMusica());
            volumenEfectos = limitar(usuario.getVolumenEfectos());
            musicaActiva = usuario.isMusicaActiva();
            efectosActivos = !usuario.isSilenciado();
            silenciado = usuario.isSilenciado();
            pistaMenu = normalizarPista(usuario.getPistaMusical());
        }
        activarHilos();
        if (!enNivel) {
            reproducirMenu();
        } else {
            aplicarVolumen();
        }
    }

    public static void setVolumenMusica(double valor) {
        volumenMusica = limitar(valor);
        aplicarVolumen();
    }

    public static void setVolumenEfectos(double valor) {
        volumenEfectos = limitar(valor);
    }

    public static void setMusicaActiva(boolean activa) {
        musicaActiva = activa;
        aplicarVolumen();
    }

    public static void setEfectosActivos(boolean activos) {
        efectosActivos = activos;
    }

    public static void setSilenciado(boolean valor) {
        silenciado = valor;
        if (valor) {
            efectosActivos = false;
        } else {
            efectosActivos = true;
        }
        aplicarVolumen();
    }

    public static void setPistaMenu(int indice) {
        pistaMenu = normalizarPista(indice);
        if (!enNivel) {
            reproducirMenu();
        }
    }

    public static int getPistaMenu() {
        return normalizarPista(pistaMenu);
    }

    public static int getTotalPistas() {
        return ARCHIVOS.length;
    }

    public static String getNombrePista(int indice, boolean ingles) {
        int i = normalizarPista(indice);
        return ingles ? NOMBRES_EN[i] : NOMBRES_ES[i];
    }

    public static boolean isSilenciado() {
        return silenciado;
    }

    public static boolean isMusicaActiva() {
        return musicaActiva;
    }

    public static double getVolumenMusica() {
        return volumenMusica;
    }

    public static double getVolumenEfectos() {
        return volumenEfectos;
    }

    /* ------------------------------------------------------------------ */
    /* Musica                                                              */
    /* ------------------------------------------------------------------ */

    /** Reproduce la pista de menu/mapa elegida por el usuario. */
    public static void reproducirMenu() {
        enNivel = false;
        nivelActual = 0;
        solicitarPista(pistaMenu);
    }

    /**
     * Cada nivel usa una pista distinta a la del menu y a la de los demas
     * niveles. Si una pista no existe se busca la siguiente disponible.
     */
    public static void reproducirNivel(int nivel) {
        int total = ARCHIVOS.length;
        enNivel = true;
        nivelActual = Math.max(1, nivel);
        int indice = Math.floorMod(pistaMenu + nivelActual, total);
        solicitarPista(indice);
    }

    public static void vistaPrevia(int indice) {
        solicitarPista(normalizarPista(indice));
    }

    /** Alias conservado para compatibilidad con el codigo anterior. */
    public static void actualizarMusica() {
        reproducirMenu();
    }

    public static void detenerMusica() {
        synchronized (LOCK) {
            pistaSolicitada = -1;
            pistaReproduciendo = -1;
            Clip clip = clipActual;
            clipActual = null;
            if (clip != null) {
                try {
                    clip.stop();
                    clip.close();
                } catch (Exception e) {
                    // Sin accion: el clip ya estaba cerrado.
                }
            }
        }
    }

    /** Detiene toda reproduccion, pero deja el motor listo para reutilizarse. */
    public static void detenerTodo() {
        enNivel = false;
        nivelActual = 0;
        detenerMusica();
        synchronized (LOCK_EFECTOS) {
            COLA_EFECTOS.clear();
            LOCK_EFECTOS.notifyAll();
        }
    }

    /** Cierre definitivo: se usa al salir de la aplicacion. */
    public static void cerrar() {
        activo = false;
        detenerMusica();
        synchronized (LOCK) {
            LOCK.notifyAll();
        }
        synchronized (LOCK_EFECTOS) {
            COLA_EFECTOS.clear();
            LOCK_EFECTOS.notifyAll();
        }
        if (hiloMusica != null) {
            hiloMusica.interrupt();
        }
        if (hiloEfectos != null) {
            hiloEfectos.interrupt();
        }
        esperar(hiloMusica);
        esperar(hiloEfectos);
    }

    private static void solicitarPista(int indice) {
        if (!activo) {
            return;
        }
        activarHilos();
        synchronized (LOCK) {
            pistaSolicitada = resolverPistaDisponible(normalizarPista(indice));
            LOCK.notifyAll();
        }
    }

    private static void activarHilos() {
        if (hiloMusica == null || !hiloMusica.isAlive()) {
            hiloMusica = new Thread(Sonido::bucleMusica, "sokoban-audio-musica");
            hiloMusica.setDaemon(true);
            hiloMusica.start();
        }
        if (hiloEfectos == null || !hiloEfectos.isAlive()) {
            hiloEfectos = new Thread(Sonido::bucleEfectos, "sokoban-audio-efectos");
            hiloEfectos.setDaemon(true);
            hiloEfectos.start();
        }
    }

    private static void bucleMusica() {
        while (activo) {
            int indice;
            synchronized (LOCK) {
                while (activo && pistaSolicitada < 0) {
                    try {
                        LOCK.wait();
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                if (!activo) {
                    return;
                }
                indice = pistaSolicitada;
                pistaSolicitada = -1;
                if (indice == pistaReproduciendo && clipActual != null && clipActual.isRunning()) {
                    aplicarVolumen();
                    continue;
                }
            }
            cambiarPista(indice);
        }
    }

    private static void cambiarPista(int indice) {
        Clip nuevo = null;
        try {
            nuevo = cargarClip(ARCHIVOS[normalizarPista(indice)]);
        } catch (Exception e) {
            avisarUnaVez("No se pudo cargar la pista " + ARCHIVOS[indice] + ": " + e.getMessage());
        }
        if (nuevo == null) {
            synchronized (LOCK) {
                pistaReproduciendo = -1;
            }
            return;
        }
        Clip anterior;
        synchronized (LOCK) {
            anterior = clipActual;
            clipActual = nuevo;
            pistaReproduciendo = indice;
            nuevo.loop(Clip.LOOP_CONTINUOUSLY);
            aplicarGanancia(nuevo, 0.0);
            nuevo.start();
        }
        // Fundido cruzado de ~550 ms sin bloquear la interfaz.
        for (int paso = 1; paso <= 11; paso++) {
            if (!activo || pistaSolicitada >= 0) {
                break;
            }
            double t = paso / 11.0;
            double actual = volumenMusicaEfectivo();
            aplicarGanancia(nuevo, actual * t);
            if (anterior != null) {
                aplicarGanancia(anterior, actual * (1.0 - t));
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        aplicarGanancia(nuevo, volumenMusicaEfectivo());
        if (anterior != null && anterior != nuevo) {
            if (pistaSolicitada >= 0) {
                aplicarGanancia(anterior, 0.0);
            }
            try {
                anterior.stop();
                anterior.close();
            } catch (Exception e) {
                // Clip ya cerrado.
            }
        }
    }

    private static void aplicarVolumen() {
        Clip clip;
        synchronized (LOCK) {
            clip = clipActual;
        }
        if (clip != null) {
            aplicarGanancia(clip, volumenMusicaEfectivo());
        }
    }

    private static double volumenMusicaEfectivo() {
        if (silenciado || !musicaActiva) {
            return 0.0;
        }
        return limitar(volumenMusica);
    }

    private static void aplicarGanancia(Clip clip, double valor) {
        if (clip == null) {
            return;
        }
        try {
            if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                return;
            }
            FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            double v = limitar(valor);
            float db;
            if (v <= 0.0001) {
                db = control.getMinimum();
            } else {
                db = (float) (20.0 * Math.log10(v));
            }
            db = Math.max(control.getMinimum(), Math.min(control.getMaximum(), db));
            control.setValue(db);
        } catch (Exception e) {
            // Algunos sistemas no permiten cambiar la ganancia; se ignora.
        }
    }

    /* ------------------------------------------------------------------ */
    /* Efectos                                                             */
    /* ------------------------------------------------------------------ */

    public static void efecto(String nombre) {
        if (!activo || !efectosActivos || silenciado || volumenEfectos <= 0.005) {
            return;
        }
        if (nombre == null) {
            return;
        }
        activarHilos();
        synchronized (LOCK_EFECTOS) {
            COLA_EFECTOS.add(nombre);
            LOCK_EFECTOS.notifyAll();
        }
    }

    private static void bucleEfectos() {
        while (activo) {
            String nombre;
            synchronized (LOCK_EFECTOS) {
                while (activo && COLA_EFECTOS.isEmpty()) {
                    try {
                        LOCK_EFECTOS.wait();
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                if (!activo) {
                    return;
                }
                nombre = COLA_EFECTOS.poll();
            }
            reproducirEfecto(nombre);
        }
    }

    private static void reproducirEfecto(String nombre) {
        String archivo = archivoEfecto(nombre);
        Clip clip = null;
        try {
            clip = cargarClip(archivo);
        } catch (Exception e) {
            avisarUnaVez("No se pudo cargar el efecto " + archivo + ": " + e.getMessage());
        }
        if (clip == null) {
            return;
        }
        try {
            aplicarGanancia(clip, limitar(volumenEfectos) * 0.9);
            clip.start();
            Thread.sleep(duracionEfecto(nombre));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            // Clip no reproducible.
        } finally {
            try {
                clip.stop();
                clip.close();
            } catch (Exception e) {
                // Clip ya cerrado.
            }
        }
    }

    private static String archivoEfecto(String nombre) {
        switch (nombre) {
            case "click":
                return "clic-btn.wav";
            case "mover":
                return "moving.wav";
            case "empujar":
                return "moving.wav";
            case "deshacer":
            case "reiniciar":
            case "pausa":
                return "clic-btn.wav";
            case "acierto":
                return "winning_sound.wav";
            case "fallo":
            case "vida":
                return "losing_sound.wav";
            case "victoria":
                return "winning_sound.wav";
            case "derrota":
                return "losing_sound.wav";
            default:
                return "clic-btn.wav";
        }
    }

    private static long duracionEfecto(String nombre) {
        switch (nombre) {
            case "click":
            case "mover":
            case "empujar":
                return 120;
            case "deshacer":
            case "reiniciar":
            case "pausa":
                return 160;
            case "acierto":
                return 1200;
            case "fallo":
            case "vida":
                return 1500;
            case "victoria":
                return 4000;
            case "derrota":
                return 3000;
            default:
                return 250;
        }
    }

    /* ------------------------------------------------------------------ */
    /* Utilidades                                                          */
    /* ------------------------------------------------------------------ */

    private static Clip cargarClip(String archivo) throws Exception {
        URL url = recursoAudio(archivo);
        if (url == null) {
            return null;
        }
        Clip clip = AudioSystem.getClip();
        try (AudioInputStream flujo = AudioSystem.getAudioInputStream(url)) {
            clip.open(flujo);
        } catch (Exception e) {
            try {
                clip.close();
            } catch (Exception ignored) {
            }
            throw e;
        }
        return clip;
    }

    private static URL recursoAudio(String archivo) {
        if (archivo == null || archivo.trim().isEmpty()) {
            return null;
        }
        String clave = archivo.trim().toLowerCase();
        if (CACHE_AUDIO.containsKey(clave)) {
            return CACHE_AUDIO.get(clave);
        }
        URL url = Sonido.class.getResource("/music/" + archivo);
        if (url == null) {
            url = Sonido.class.getResource("/" + archivo);
        }
        if (url == null) {
            String[] bases = {"src/music", "music", "build/classes/music"};
            for (String base : bases) {
                File archivoFisico = new File(base, archivo);
                if (archivoFisico.isFile()) {
                    try {
                        url = archivoFisico.toURI().toURL();
                    } catch (Exception e) {
                        url = null;
                    }
                    break;
                }
            }
        }
        CACHE_AUDIO.put(clave, url);
        if (url == null) {
            avisarUnaVez("Archivo de audio no encontrado: " + archivo);
        }
        return url;
    }

    private static boolean pistaDisponible(int indice) {
        return recursoAudio(ARCHIVOS[normalizarPista(indice)]) != null;
    }

    private static int resolverPistaDisponible(int indice) {
        int total = ARCHIVOS.length;
        for (int i = 0; i < total; i++) {
            int candidato = (indice + i) % total;
            if (pistaDisponible(candidato)) {
                return candidato;
            }
        }
        return indice;
    }

    private static int normalizarPista(int indice) {
        return Math.floorMod(indice, ARCHIVOS.length);
    }

    private static double limitar(double valor) {
        return Math.max(0.0, Math.min(1.0, valor));
    }

    private static void avisarUnaVez(String mensaje) {
        if (AVISOS.add(mensaje)) {
            System.err.println("[Audio] " + mensaje);
        }
    }

    private static void esperar(Thread hilo) {
        if (hilo == null) {
            return;
        }
        try {
            hilo.join(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
