package sokoban;

import java.awt.Color;

public class Caja extends Entidad {
    public Caja(int x, int y) {
        super(x, y, '$');
    }

    @Override
    public String getNombre(boolean ingles) {
        return ingles ? "Box" : "Caja";
    }

    @Override
    public Color getColor() {
        return new Color(150, 96, 52);
    }

    @Override
    public boolean esSolida() {
        return true;
    }
}
