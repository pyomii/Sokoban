package sokoban;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class AvatarPanel extends JPanel {
    private static final Color[] COLORES = {
        new Color(245, 166, 35),
        new Color(64, 190, 120),
        new Color(91, 155, 213),
        new Color(196, 116, 214),
        new Color(230, 110, 110),
        new Color(86, 188, 190),
        new Color(180, 150, 80),
        new Color(120, 160, 220)
    };

    private String avatarId;
    private final int tamano;

    public AvatarPanel(String avatarId, int tamano) {
        this.avatarId = Usuario.normalizarAvatar(avatarId);
        this.tamano = tamano;
        setOpaque(false);
        setPreferredSize(new Dimension(tamano, tamano));
    }

    public void setAvatarId(String avatarId) {
        this.avatarId = Usuario.normalizarAvatar(avatarId);
        repaint();
    }

    public String getAvatarId() {
        return avatarId;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int lado = Math.min(getWidth(), getHeight());
        if (lado <= 2) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        Shape recorte = new Ellipse2D.Float(1, 1, lado - 2, lado - 2);
        g2.setClip(recorte);
        ImageIcon icono = RecursosVisuales.iconoSinFondo(avatarId + ".png", lado, lado);
        if (icono != null) {
            int ancho = icono.getIconWidth();
            int alto = icono.getIconHeight();
            double escala = Math.max((double) lado / ancho, (double) lado / alto);
            int anchoFinal = (int) Math.ceil(ancho * escala);
            int altoFinal = (int) Math.ceil(alto * escala);
            int x = (lado - anchoFinal) / 2;
            int y = (lado - altoFinal) / 2;
            g2.drawImage(icono.getImage(), x, y, anchoFinal, altoFinal, this);
        } else {
            int indice = numeroAvatar() - 1;
            Color color = COLORES[Math.floorMod(indice, COLORES.length)];
            g2.setColor(color);
            g2.fillOval(2, 2, lado - 4, lado - 4);
            g2.setColor(new Color(25, 25, 30));
            int ojo = Math.max(3, lado / 9);
            g2.fillOval(lado / 3 - ojo / 2, lado / 3, ojo, ojo);
            g2.fillOval(lado * 2 / 3 - ojo / 2, lado / 3, ojo, ojo);
            g2.drawArc(lado / 3, lado / 2, lado / 3, lado / 4, 200, 140);
            g2.setFont(Fuentes.deNegrita(Math.max(10, lado / 3)));
            g2.setColor(Color.WHITE);
            g2.drawString(String.valueOf(numeroAvatar()), lado / 2 - 5, lado - 4);
        }
        g2.setClip(null);
        g2.setColor(new Color(120, 80, 40));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(1, 1, lado - 3, lado - 3);
        g2.dispose();
    }

    private int numeroAvatar() {
        try {
            return Integer.parseInt(avatarId.substring(2));
        } catch (Exception e) {
            return 1;
        }
    }
}
