package sokoban;

import java.awt.Color;

public class Pared extends Entidad {
    public Pared(int x, int y) {
        super(x, y, '#');
    }

    @Override
    public String getNombre(boolean ingles) {
        return ingles ? "Wall" : "Pared";
    }

    @Override
    public Color getColor() {
        return new Color(72, 82, 104);
    }

    @Override
    public boolean esSolida() {
        return true;
    }
}
