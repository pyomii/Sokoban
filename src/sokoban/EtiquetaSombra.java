package sokoban;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class EtiquetaSombra extends JLabel {
    public EtiquetaSombra(int alineacion) {
        super("", alineacion);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        String texto = getText();
        if (texto != null && !texto.isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int ancho = fm.stringWidth(texto);
            int x;
            if (getHorizontalAlignment() == SwingConstants.RIGHT) {
                x = getWidth() - ancho;
            } else if (getHorizontalAlignment() == SwingConstants.CENTER) {
                x = (getWidth() - ancho) / 2;
            } else {
                x = 0;
            }
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(new Color(30, 18, 6, 200));
            g2.drawString(texto, x + 2, y + 2);
            g2.drawString(texto, x + 1, y + 1);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
