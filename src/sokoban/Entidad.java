package sokoban;

import java.awt.Color;

public abstract class Entidad {
    protected int x;
    protected int y;
    private final char simbolo;

    protected Entidad(int x, int y, char simbolo) {
        this.x = x;
        this.y = y;
        this.simbolo = simbolo;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosicion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public char getSimbolo() {
        return simbolo;
    }

    public abstract String getNombre(boolean ingles);

    public abstract Color getColor();

    public boolean esSolida() {
        return false;
    }
}
