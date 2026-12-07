package sokoban;

public class Mensaje {
    private final String textoEspanol;
    private final String textoIngles;

    public Mensaje(String textoEspanol, String textoIngles) {
        this.textoEspanol = textoEspanol;
        this.textoIngles = textoIngles;
    }

    public String getTexto(boolean ingles) {
        return ingles ? textoIngles : textoEspanol;
    }
}
