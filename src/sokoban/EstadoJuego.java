package sokoban;

import java.util.List;

public class EstadoJuego {
    private final int numeroNivel;
    private final String nombreNivel;
    private final String nombreNivelIngles;
    private final int movimientos;
    private final int empujes;
    private final int limiteMovimientos;
    private final int puntaje;
    private final int vidas;
    private final int fallos;
    private final int puntajeNivel;
    private final long tiempoNivel;
    private final int fallosNivel;
    private final long tiempoRestante;
    private final long tiempoJugado;
    private final boolean pausado;
    private final boolean victoriaNivel;
    private final boolean juegoTerminado;
    private final int archivosBinarios;
    private final int casillasAlcanzables;
    private final int cajasEnObjetivo;
    private final int totalCajas;
    private final char[][] celdas;
    private final List<Entidad> entidades;
    private final Mensaje mensaje;

    public EstadoJuego(int numeroNivel, String nombreNivel, String nombreNivelIngles,
                       int movimientos, int empujes, int limiteMovimientos, int puntaje, int vidas, int fallos,
                       int puntajeNivel, long tiempoNivel, int fallosNivel,
                       long tiempoRestante, long tiempoJugado, boolean pausado, boolean victoriaNivel,
                       boolean juegoTerminado, int archivosBinarios, int casillasAlcanzables,
                       int cajasEnObjetivo, int totalCajas, char[][] celdas,
                       List<Entidad> entidades, Mensaje mensaje) {
        this.numeroNivel = numeroNivel;
        this.nombreNivel = nombreNivel;
        this.nombreNivelIngles = nombreNivelIngles;
        this.movimientos = movimientos;
        this.empujes = empujes;
        this.limiteMovimientos = limiteMovimientos;
        this.puntaje = puntaje;
        this.vidas = vidas;
        this.fallos = fallos;
        this.puntajeNivel = puntajeNivel;
        this.tiempoNivel = tiempoNivel;
        this.fallosNivel = fallosNivel;
        this.tiempoRestante = tiempoRestante;
        this.tiempoJugado = tiempoJugado;
        this.pausado = pausado;
        this.victoriaNivel = victoriaNivel;
        this.juegoTerminado = juegoTerminado;
        this.archivosBinarios = archivosBinarios;
        this.casillasAlcanzables = casillasAlcanzables;
        this.cajasEnObjetivo = cajasEnObjetivo;
        this.totalCajas = totalCajas;
        this.celdas = celdas;
        this.entidades = entidades;
        this.mensaje = mensaje;
    }

    public int getNumeroNivel() {
        return numeroNivel;
    }

    public String getNombreNivel(boolean ingles) {
        return ingles ? nombreNivelIngles : nombreNivel;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public int getEmpujes() {
        return empujes;
    }

    public int getLimiteMovimientos() {
        return limiteMovimientos;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getVidas() {
        return vidas;
    }

    public int getFallos() {
        return fallos;
    }

    public int getPuntajeNivel() {
        return puntajeNivel;
    }

    public long getTiempoNivel() {
        return tiempoNivel;
    }

    public int getFallosNivel() {
        return fallosNivel;
    }

    public long getTiempoRestante() {
        return tiempoRestante;
    }

    public long getTiempoJugado() {
        return tiempoJugado;
    }

    public boolean isPausado() {
        return pausado;
    }

    public boolean isVictoriaNivel() {
        return victoriaNivel;
    }

    public boolean isJuegoTerminado() {
        return juegoTerminado;
    }

    public int getArchivosBinarios() {
        return archivosBinarios;
    }

    public int getCasillasAlcanzables() {
        return casillasAlcanzables;
    }

    public int getCajasEnObjetivo() {
        return cajasEnObjetivo;
    }

    public int getTotalCajas() {
        return totalCajas;
    }

    public char[][] getCeldas() {
        return celdas;
    }

    public List<Entidad> getEntidades() {
        return entidades;
    }

    public Mensaje getMensaje() {
        return mensaje;
    }
}
