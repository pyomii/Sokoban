package sokoban;

public class EventoJuego {
    public enum Tipo {
        ARRIBA,
        ABAJO,
        IZQUIERDA,
        DERECHA,
        DESHACER,
        REINICIAR,
        PAUSA,
        CONTINUAR,
        SIGUIENTE
    }

    private final Tipo tipo;

    public EventoJuego(Tipo tipo) {
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public static EventoJuego desdeDireccion(int dx, int dy) {
        if (dy < 0) {
            return new EventoJuego(Tipo.ARRIBA);
        }
        if (dy > 0) {
            return new EventoJuego(Tipo.ABAJO);
        }
        if (dx < 0) {
            return new EventoJuego(Tipo.IZQUIERDA);
        }
        return new EventoJuego(Tipo.DERECHA);
    }
}
