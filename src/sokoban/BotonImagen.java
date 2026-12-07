package sokoban;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JButton;

public class BotonImagen extends JButton {
    private static BufferedImage imagen;

    public BotonImagen() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean dibujado = dibujarFondo(g2);
        Color base = getBackground();
        if (base == null) {
            base = Estilos.ACENTO;
        }
        Color tinte;
        if (!isEnabled()) {
            tinte = new Color(45, 45, 45, 150);
        } else if (getModel().isPressed()) {
            tinte = new Color(28, 18, 8, 95);
        } else if (getModel().isRollover()) {
            tinte = new Color(255, 245, 210, 55);
        } else {
            tinte = new Color(base.getRed(), base.getGreen(), base.getBlue(), 70);
        }
        if (dibujado) {
            aplicarTinte(g2, tinte);
        } else {
            g2.setColor(base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            if (tinte != null) {
                g2.setColor(tinte);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private boolean dibujarFondo(Graphics2D g2) {
        BufferedImage img = imagen();
        int ancho = getWidth();
        int alto = getHeight();
        if (img == null || ancho <= 0 || alto <= 0) {
            return false;
        }
        int origenAncho = img.getWidth();
        int origenAlto = img.getHeight();
        int corteIzquierdo = Math.min(origenAncho / 3, 150);
        int corteDerecho = Math.min(origenAncho / 4, 110);
        double escala = (double) alto / origenAlto;
        int destinoIzquierdo = (int) Math.round(corteIzquierdo * escala);
        int destinoDerecho = (int) Math.round(corteDerecho * escala);
        if (destinoIzquierdo + destinoDerecho < ancho) {
            g2.drawImage(img, 0, 0, destinoIzquierdo, alto,
                    0, 0, corteIzquierdo, origenAlto, null);
            g2.drawImage(img, destinoIzquierdo, 0, ancho - destinoDerecho, alto,
                    corteIzquierdo, 0, origenAncho - corteDerecho, origenAlto, null);
            g2.drawImage(img, ancho - destinoDerecho, 0, ancho, alto,
                    origenAncho - corteDerecho, 0, origenAncho, origenAlto, null);
        } else {
            g2.drawImage(img, 0, 0, ancho, alto, null);
        }
        return true;
    }

    private void aplicarTinte(Graphics2D g2, Color tinte) {
        if (tinte == null) {
            return;
        }
        int ancho = getWidth();
        int alto = getHeight();
        if (ancho <= 0 || alto <= 0) {
            return;
        }
        BufferedImage capa = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gc = capa.createGraphics();
        gc.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        gc.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        dibujarFondo(gc);
        gc.setComposite(AlphaComposite.SrcAtop);
        gc.setColor(tinte);
        gc.fillRect(0, 0, ancho, alto);
        gc.dispose();
        g2.drawImage(capa, 0, 0, null);
    }

    private static BufferedImage imagen() {
        if (imagen == null) {
            ImageIcon icono = RecursosVisuales.icono("btn.jpg");
            if (icono != null) {
                imagen = quitarFondoBlanco(icono);
            }
        }
        return imagen;
    }

    private static BufferedImage quitarFondoBlanco(ImageIcon icono) {
        int ancho = icono.getIconWidth();
        int alto = icono.getIconHeight();
        if (ancho <= 0 || alto <= 0) {
            return null;
        }
        BufferedImage salida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = salida.createGraphics();
        g2.drawImage(icono.getImage(), 0, 0, null);
        g2.dispose();
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int argb = salida.getRGB(x, y);
                int alfa = (argb >>> 24) & 0xff;
                if (alfa == 0) {
                    continue;
                }
                int rojo = (argb >> 16) & 0xff;
                int verde = (argb >> 8) & 0xff;
                int azul = argb & 0xff;
                int minimo = Math.min(rojo, Math.min(verde, azul));
                if (minimo >= 238) {
                    salida.setRGB(x, y, 0);
                } else if (minimo > 220) {
                    int nuevoAlfa = Math.min(alfa, (238 - minimo) * 255 / 18);
                    salida.setRGB(x, y, (nuevoAlfa << 24) | (argb & 0x00ffffff));
                }
            }
        }
        return salida;
    }
}
