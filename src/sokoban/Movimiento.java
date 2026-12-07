package sokoban;

public class Movimiento {
    private final int jugadorX;
    private final int jugadorY;
    private final Caja caja;
    private final int cajaX;
    private final int cajaY;
    private final int movimientos;
    private final int empujes;
    private final int puntaje;
    private final boolean empujado;

    public Movimiento(int jugadorX, int jugadorY, Caja caja, int cajaX, int cajaY,
                      int movimientos, int empujes, int puntaje) {
        this.jugadorX = jugadorX;
        this.jugadorY = jugadorY;
        this.caja = caja;
        this.cajaX = cajaX;
        this.cajaY = cajaY;
        this.movimientos = movimientos;
        this.empujes = empujes;
        this.puntaje = puntaje;
        this.empujado = caja != null;
    }

    public int getJugadorX() {
        return jugadorX;
    }

    public int getJugadorY() {
        return jugadorY;
    }

    public Caja getCaja() {
        return caja;
    }

    public int getCajaX() {
        return cajaX;
    }

    public int getCajaY() {
        return cajaY;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public int getEmpujes() {
        return empujes;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public boolean isEmpujado() {
        return empujado;
    }
}
