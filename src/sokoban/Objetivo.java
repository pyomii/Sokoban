package sokoban;

import java.awt.Color;

public class Objetivo extends Entidad {
    public Objetivo(int x, int y) {
        super(x, y, '.');
    }

    @Override
    public String getNombre(boolean ingles) {
        return ingles ? "Goal" : "Objetivo";
    }

    @Override
    public Color getColor() {
        return new Color(64, 190, 120);
    }
}
