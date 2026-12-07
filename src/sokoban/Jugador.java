package sokoban;

import java.awt.Color;

public class Jugador extends Entidad {
    public Jugador(int x, int y) {
        super(x, y, '@');
    }

    @Override
    public String getNombre(boolean ingles) {
        return ingles ? "Player" : "Jugador";
    }

    @Override
    public Color getColor() {
        return new Color(245, 166, 35);
    }
}
