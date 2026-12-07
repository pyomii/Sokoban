package sokoban;

public class ResultadoNivel {
    public final boolean victoria;
    public final int nivel;
    public final String nombreNivel;
    public final int movimientos;
    public final int puntajeNivel;
    public final int puntajeTotal;
    public final int fallosNivel;
    public final long tiempoNivel;
    public final long tiempoRestante;
    public final int cajasEnObjetivo;
    public final int totalCajas;
    public final int estrellas;

    public ResultadoNivel(boolean victoria, int nivel, String nombreNivel, int movimientos,
                          int puntajeNivel, int puntajeTotal, int fallosNivel, long tiempoNivel,
                          long tiempoRestante, int cajasEnObjetivo, int totalCajas, int estrellas) {
        this.victoria = victoria;
        this.nivel = nivel;
        this.nombreNivel = nombreNivel;
        this.movimientos = movimientos;
        this.puntajeNivel = puntajeNivel;
        this.puntajeTotal = puntajeTotal;
        this.fallosNivel = fallosNivel;
        this.tiempoNivel = tiempoNivel;
        this.tiempoRestante = tiempoRestante;
        this.cajasEnObjetivo = cajasEnObjetivo;
        this.totalCajas = totalCajas;
        this.estrellas = Math.max(0, Math.min(3, estrellas));
    }
}
