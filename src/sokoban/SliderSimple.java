package sokoban;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JSlider;
import javax.swing.plaf.basic.BasicSliderUI;

public class SliderSimple extends BasicSliderUI {
    public SliderSimple(JSlider slider) {
        super(slider);
    }

    @Override
    public void paintTrack(Graphics g) {
    }

    @Override
    public void paintFocus(Graphics g) {
    }

    @Override
    public void paintThumb(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int diametro = Math.max(14, thumbRect.height);
        int cx = thumbRect.x + thumbRect.width / 2;
        int cy = thumbRect.y + thumbRect.height / 2;
        g2.setColor(new Color(255, 249, 231));
        g2.fillOval(cx - diametro / 2, cy - diametro / 2, diametro, diametro);
        g2.setColor(new Color(120, 78, 36));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(cx - diametro / 2, cy - diametro / 2, diametro, diametro);
        g2.dispose();
    }
}
