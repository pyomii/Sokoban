package sokoban;

public abstract class Juego {
    private final String nombre;

    protected Juego(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public abstract void iniciar();

    public abstract void actualizar();

    public abstract String dibujar();

    public abstract boolean verificarVictoria();

    public abstract void detener();
}
