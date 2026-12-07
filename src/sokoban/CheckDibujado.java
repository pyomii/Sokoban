package sokoban;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JCheckBox;

public class CheckDibujado extends JCheckBox {
    private final Color color;

    public CheckDibujado(Color color) {
        this.color = color;
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (!isSelected() || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(2.5f, getHeight() / 8f),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int w = getWidth();
        int h = getHeight();
        g2.drawLine(w * 24 / 100, h * 52 / 100, w * 43 / 100, h * 70 / 100);
        g2.drawLine(w * 43 / 100, h * 70 / 100, w * 78 / 100, h * 32 / 100);
        g2.dispose();
    }
}
