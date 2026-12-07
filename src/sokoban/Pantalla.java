package sokoban;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public abstract class Pantalla extends JPanel {
    protected final VentanaPrincipal ventana;
    private final String nombre;
    private ImageIcon fondo;
    private int velo;

    protected Pantalla(VentanaPrincipal ventana, String nombre) {
        this.ventana = ventana;
        this.nombre = nombre;
        this.velo = 110;
        setBackground(Estilos.FONDO);
        setLayout(new java.awt.BorderLayout());
    }

    public String getNombre() {
        return nombre;
    }

    protected void setFondo(String ruta) {
        setFondo(ruta, 110);
    }

    protected void setFondo(String ruta, int velo) {
        this.fondo = RecursosVisuales.icono(ruta);
        this.velo = Math.max(0, Math.min(220, velo));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (fondo == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Image imagen = fondo.getImage();
        int anchoImagen = imagen.getWidth(this);
        int altoImagen = imagen.getHeight(this);
        if (anchoImagen > 0 && altoImagen > 0 && getWidth() > 0 && getHeight() > 0) {
            double escala = Math.max((double) getWidth() / anchoImagen, (double) getHeight() / altoImagen);
            int ancho = (int) Math.ceil(anchoImagen * escala);
            int alto = (int) Math.ceil(altoImagen * escala);
            g2.drawImage(imagen, (getWidth() - ancho) / 2, (getHeight() - alto) / 2, ancho, alto, this);
            if (velo > 0) {
                g2.setColor(new Color(16, 13, 24, velo));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        }
        g2.dispose();
    }

    public void mostrar() {
        setVisible(true);
        refrescar();
    }

    public void ocultar() {
        setVisible(false);
    }

    public void liberar() {
    }

    public abstract void refrescar();

    protected String t(String espanol, String ingles) {
        return ventana.isIngles() ? ingles : espanol;
    }
}
