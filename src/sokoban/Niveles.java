package sokoban;

public class Niveles {
    private Niveles() {
    }

    public static Nivel crear(int numero) {
        switch (numero) {
            case 1:
                return new NivelUno();
            case 2:
                return new NivelDos();
            case 3:
                return new NivelTres();
            case 4:
                return new NivelCuatro();
            case 5:
                return new NivelCinco();
            default:
                return new NivelUno();
        }
    }

    public static int total() {
        return 5;
    }
}
