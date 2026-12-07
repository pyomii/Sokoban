package sokoban;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nombreUsuario;
    private String nombreCompleto;
    private String hashContrasena;
    private String sal;
    private long fechaRegistro;
    private long ultimaSesion;
    private String avatarId;
    private String idioma;
    private double volumenMusica;
    private double volumenEfectos;
    private boolean silenciado;
    private boolean musicaActiva;
    private int pistaMusical;
    private int partidasJugadas;
    private int nivelesCompletados;
    private long tiempoTotal;
    private int puntajeGeneral;
    private int fallosTotales;
    private int[] mejoresPuntajes;
    private List<String> historial;
    private boolean introVisto;

    public Usuario(String nombreUsuario, String nombreCompleto, String hashContrasena, String sal) {
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.hashContrasena = hashContrasena;
        this.sal = sal;
        this.fechaRegistro = System.currentTimeMillis();
        this.ultimaSesion = this.fechaRegistro;
        this.avatarId = "av1";
        this.idioma = "es";
        this.volumenMusica = 0.7;
        this.volumenEfectos = 0.8;
        this.silenciado = false;
        this.musicaActiva = true;
        this.pistaMusical = 0;
        this.partidasJugadas = 0;
        this.nivelesCompletados = 0;
        this.tiempoTotal = 0;
        this.puntajeGeneral = 0;
        this.fallosTotales = 0;
        this.mejoresPuntajes = new int[Niveles.total()];
        this.historial = new ArrayList<>();
        this.introVisto = false;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getHashContrasena() {
        return hashContrasena;
    }

    public void setHashContrasena(String hashContrasena) {
        this.hashContrasena = hashContrasena;
    }

    public String getSal() {
        return sal;
    }

    public void setSal(String sal) {
        this.sal = sal;
    }

    public long getFechaRegistro() {
        return fechaRegistro;
    }

    public long getUltimaSesion() {
        return ultimaSesion;
    }

    public void setUltimaSesion(long ultimaSesion) {
        this.ultimaSesion = ultimaSesion;
    }

    public String getAvatarId() {
        return normalizarAvatar(avatarId);
    }

    public void setAvatarId(String avatarId) {
        this.avatarId = normalizarAvatar(avatarId);
    }

    public static String normalizarAvatar(String avatarId) {
        if (avatarId == null || avatarId.trim().isEmpty()) {
            return "av1";
        }
        String limpio = avatarId.trim().toLowerCase();
        if (limpio.startsWith("avatar")) {
            limpio = limpio.substring(6);
        } else if (limpio.startsWith("av")) {
            limpio = limpio.substring(2);
        }
        int numero;
        try {
            numero = Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            numero = 1;
        }
        if (numero < 1 || numero > 8) {
            numero = 1;
        }
        return "av" + numero;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }

    public double getVolumenMusica() {
        return volumenMusica;
    }

    public void setVolumenMusica(double volumenMusica) {
        this.volumenMusica = volumenMusica;
    }

    public double getVolumenEfectos() {
        return volumenEfectos;
    }

    public void setVolumenEfectos(double volumenEfectos) {
        this.volumenEfectos = volumenEfectos;
    }

    public boolean isSilenciado() {
        return silenciado;
    }

    public void setSilenciado(boolean silenciado) {
        this.silenciado = silenciado;
    }

    public boolean isMusicaActiva() {
        return musicaActiva;
    }

    public void setMusicaActiva(boolean musicaActiva) {
        this.musicaActiva = musicaActiva;
    }

    public int getPistaMusical() {
        return Math.floorMod(pistaMusical, Sonido.getTotalPistas());
    }

    public void setPistaMusical(int pistaMusical) {
        this.pistaMusical = Math.floorMod(pistaMusical, Sonido.getTotalPistas());
    }

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public int getFallosTotales() {
        return fallosTotales;
    }

    public int[] getMejoresPuntajes() {
        if (mejoresPuntajes == null) {
            mejoresPuntajes = new int[Niveles.total()];
        }
        return mejoresPuntajes.clone();
    }

    public int getMejorPuntaje(int nivel) {
        int[] mejores = getMejoresPuntajes();
        int indice = nivel - 1;
        if (indice < 0 || indice >= mejores.length) {
            return 0;
        }
        return mejores[indice];
    }

    public int getNivelesCompletados() {
        return nivelesCompletados;
    }

    public long getTiempoTotal() {
        return tiempoTotal;
    }

    public int getPuntajeGeneral() {
        return puntajeGeneral;
    }

    public List<String> getHistorial() {
        if (historial == null) {
            historial = new ArrayList<>();
        }
        return historial;
    }

    public boolean isIntroVisto() {
        return introVisto;
    }

    public void setIntroVisto(boolean introVisto) {
        this.introVisto = introVisto;
    }

    public void registrarSesion() {
        this.ultimaSesion = System.currentTimeMillis();
    }

    /** Se llama una sola vez al comenzar una partida nueva en una ranura. */
    public void registrarInicioPartida() {
        partidasJugadas++;
        this.ultimaSesion = System.currentTimeMillis();
    }

    /**
     * Actualiza las estadisticas al terminar un nivel. El puntaje general solo
     * suma la mejora sobre el mejor puntaje historico de ese nivel, de modo que
     * repetir un nivel para mejorar no infle artificialmente el ranking.
     */
    public void registrarNivelCompletado(int nivel, int puntajeNivel, long tiempoNivel, int fallos) {
        nivelesCompletados++;
        tiempoTotal += Math.max(0, tiempoNivel);
        fallosTotales += Math.max(0, fallos);
        if (mejoresPuntajes == null || mejoresPuntajes.length < Niveles.total()) {
            int[] nuevos = new int[Niveles.total()];
            if (mejoresPuntajes != null) {
                System.arraycopy(mejoresPuntajes, 0, nuevos, 0,
                        Math.min(mejoresPuntajes.length, nuevos.length));
            }
            mejoresPuntajes = nuevos;
        }
        int indice = Math.max(0, Math.min(nivel - 1, mejoresPuntajes.length - 1));
        if (puntajeNivel > mejoresPuntajes[indice]) {
            puntajeGeneral += puntajeNivel - mejoresPuntajes[indice];
            mejoresPuntajes[indice] = puntajeNivel;
        }
        agregarHistorial("Nivel " + nivel + " | Puntaje " + puntajeNivel
                + " | Tiempo " + tiempoNivel + "s | Fallos " + fallos);
    }

    /** Se llama cuando el jugador pierde todas las vidas o se queda sin tiempo. */
    public void registrarPartidaFallida(int nivel, long tiempoNivel, int fallos) {
        tiempoTotal += Math.max(0, tiempoNivel);
        fallosTotales += Math.max(0, fallos);
        agregarHistorial("Derrota nivel " + nivel + " | Tiempo " + tiempoNivel + "s | Fallos " + fallos);
    }

    private void agregarHistorial(String detalle) {
        if (historial == null) {
            historial = new ArrayList<>();
        }
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        historial.add(fecha + " | " + detalle);
        while (historial.size() > 60) {
            historial.remove(0);
        }
    }
}
