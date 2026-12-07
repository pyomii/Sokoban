package sokoban;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class Estilos {
    public static final Color FONDO = new Color(24, 28, 38);
    public static final Color PANEL = new Color(36, 43, 59);
    public static final Color PANEL_CLARO = new Color(48, 57, 78);
    public static final Color TEXTO = new Color(239, 235, 226);
    public static final Color TEXTO_SUAVE = new Color(174, 181, 198);
    public static final Color ACENTO = new Color(245, 166, 35);
    public static final Color VERDE = new Color(64, 190, 120);
    public static final Color ROJO = new Color(220, 92, 92);
    public static final Color MARRON = new Color(96, 58, 24);
    public static final Color MARRON_OSCURO = new Color(62, 36, 14);
    public static final Color CREMA_TEXTO = new Color(255, 244, 214);
    public static final Font TITULO = Fuentes.deNegrita(30);
    public static final Font SUBTITULO = Fuentes.deNegrita(22);
    public static final Font TEXTO_NORMAL = Fuentes.de(16);
    public static final Font TEXTO_PEQUENO = Fuentes.de(14);

    private Estilos() {
    }

    public static JButton boton(String texto) {
        JButton boton = new BotonImagen();
        boton.setText(texto);
        boton.setFont(Fuentes.deNegrita(17));
        boton.setBackground(ACENTO);
        boton.setForeground(new Color(45, 28, 12));
        boton.setBorder(BorderFactory.createEmptyBorder(10, 28, 10, 28));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static JButton botonSecundario(String texto) {
        JButton boton = boton(texto);
        boton.setBackground(PANEL_CLARO);
        boton.setForeground(TEXTO);
        return boton;
    }

    public static JButton botonTexto(String texto, Color color, int tamano) {
        JButton boton = new JButton(texto);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder());
        boton.setFont(Fuentes.deNegrita(tamano));
        boton.setForeground(color);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static void estiloCampo(JTextField campo, int tamano, Color color) {
        campo.setOpaque(false);
        campo.setBorder(BorderFactory.createEmptyBorder());
        campo.setFont(Fuentes.de(tamano));
        campo.setForeground(color);
        campo.setCaretColor(color);
        campo.setSelectionColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 70));
    }

    public static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(TEXTO_NORMAL);
        etiqueta.setForeground(TEXTO);
        return etiqueta;
    }

    public static JLabel titulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(TITULO);
        etiqueta.setForeground(ACENTO);
        return etiqueta;
    }

    public static JPanel panel() {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL);
        return panel;
    }
}
