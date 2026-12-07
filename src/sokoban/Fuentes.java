package sokoban;

import java.awt.Font;
import java.io.File;
import java.io.InputStream;

public final class Fuentes {
    private static final String REGULAR = "Mochibop-Demo.ttf";
    private static final String NEGRITA = "MochibopBold-Demo.ttf";
    private static Font regular;
    private static Font negrita;

    private Fuentes() {
    }

    public static Font regular() {
        if (regular == null) {
            regular = cargar(REGULAR);
        }
        return regular;
    }

    public static Font negrita() {
        if (negrita == null) {
            negrita = cargar(NEGRITA);
        }
        return negrita;
    }

    public static Font de(int tamano) {
        return regular().deriveFont((float) tamano);
    }

    public static Font deNegrita(int tamano) {
        return negrita().deriveFont((float) tamano);
    }

    private static Font cargar(String nombre) {
        try {
            File archivo = new File("src/fuentes", nombre);
            if (archivo.isFile()) {
                return Font.createFont(Font.TRUETYPE_FONT, archivo);
            }
            InputStream entrada = Fuentes.class.getResourceAsStream("/fuentes/" + nombre);
            if (entrada != null) {
                return Font.createFont(Font.TRUETYPE_FONT, entrada);
            }
        } catch (Exception e) {
            System.err.println("No se pudo cargar la fuente " + nombre + ": " + e.getMessage());
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    }
}
