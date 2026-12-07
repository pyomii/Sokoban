package sokoban;

import java.io.Serializable;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;

    private int nivelActual;
    private int nivelDesbloqueado;
    private boolean[] completados;
    private int movimientos;
    private int empujes;
    private int puntaje;
    private int vidas;
    private int fallos;
    private long tiempoRestante;
    private long tiempoJugado;
    private int jugadorX;
    private int jugadorY;
    private int[][] cajas;
    private int[] puntajesNivel;
    private int[] estrellasNivel;
    private long fechaInicio;
    private long fechaGuardado;
    private String nombreRanura;

    public Partida() {
        this.nivelActual = 1;
        this.nivelDesbloqueado = 1;
        this.completados = new boolean[Niveles.total()];
        this.puntajesNivel = new int[Niveles.total()];
        this.estrellasNivel = new int[Niveles.total()];
        this.vidas = JuegoSokoban.VIDAS_INICIALES;
        this.tiempoRestante = Niveles.crear(1).getTiempoLimite();
        this.fechaInicio = System.currentTimeMillis();
        this.fechaGuardado = this.fechaInicio;
        this.nombreRanura = "";
    }

    public int getNivelActual() {
        return nivelActual;
    }

    public void setNivelActual(int nivelActual) {
        this.nivelActual = nivelActual;
    }

    public int getNivelDesbloqueado() {
        return nivelDesbloqueado;
    }

    public void setNivelDesbloqueado(int nivelDesbloqueado) {
        this.nivelDesbloqueado = nivelDesbloqueado;
    }

    public boolean[] getCompletados() {
        return completados == null ? new boolean[Niveles.total()] : completados.clone();
    }

    public void setCompletados(boolean[] completados) {
        this.completados = completados == null ? new boolean[Niveles.total()] : completados.clone();
    }

    public int getMovimientos() {
        return movimientos;
    }

    public void setMovimientos(int movimientos) {
        this.movimientos = movimientos;
    }

    public int getEmpujes() {
        return empujes;
    }

    public void setEmpujes(int empujes) {
        this.empujes = empujes;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public int getVidas() {
        return vidas;
    }

    public void setVidas(int vidas) {
        this.vidas = vidas;
    }

    public int getFallos() {
        return fallos;
    }

    public void setFallos(int fallos) {
        this.fallos = fallos;
    }

    public long getTiempoRestante() {
        return tiempoRestante;
    }

    public void setTiempoRestante(long tiempoRestante) {
        this.tiempoRestante = tiempoRestante;
    }

    public long getTiempoJugado() {
        return tiempoJugado;
    }

    public void setTiempoJugado(long tiempoJugado) {
        this.tiempoJugado = tiempoJugado;
    }

    public int getJugadorX() {
        return jugadorX;
    }

    public void setJugadorX(int jugadorX) {
        this.jugadorX = jugadorX;
    }

    public int getJugadorY() {
        return jugadorY;
    }

    public void setJugadorY(int jugadorY) {
        this.jugadorY = jugadorY;
    }

    public int[] getPuntajesNivel() {
        if (puntajesNivel == null) {
            return new int[Niveles.total()];
        }
        return puntajesNivel.clone();
    }

    public void setPuntajesNivel(int[] puntajesNivel) {
        this.puntajesNivel = puntajesNivel == null ? new int[Niveles.total()] : puntajesNivel.clone();
    }

    public int[] getEstrellasNivel() {
        if (estrellasNivel == null) {
            return new int[Niveles.total()];
        }
        return estrellasNivel.clone();
    }

    public void setEstrellasNivel(int[] estrellasNivel) {
        this.estrellasNivel = estrellasNivel == null ? new int[Niveles.total()] : estrellasNivel.clone();
    }

    public long getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(long fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public long getFechaGuardado() {
        return fechaGuardado;
    }

    public void setFechaGuardado(long fechaGuardado) {
        this.fechaGuardado = fechaGuardado;
    }

    public String getNombreRanura() {
        return nombreRanura == null ? "" : nombreRanura;
    }

    public void setNombreRanura(String nombreRanura) {
        this.nombreRanura = nombreRanura;
    }

    public int getPorcentajeCompletado() {
        int total = Niveles.total();
        int hechos = 0;
        boolean[] copia = getCompletados();
        for (int i = 0; i < Math.min(total, copia.length); i++) {
            if (copia[i]) {
                hechos++;
            }
        }
        return total == 0 ? 0 : (int) Math.round(100.0 * hechos / total);
    }

    public int[][] getCajas() {
        if (cajas == null) {
            return new int[0][0];
        }
        int[][] copia = new int[cajas.length][];
        for (int i = 0; i < cajas.length; i++) {
            copia[i] = cajas[i].clone();
        }
        return copia;
    }

    public void setCajas(int[][] cajas) {
        if (cajas == null) {
            this.cajas = new int[0][0];
            return;
        }
        this.cajas = new int[cajas.length][];
        for (int i = 0; i < cajas.length; i++) {
            this.cajas[i] = cajas[i].clone();
        }
    }
}
