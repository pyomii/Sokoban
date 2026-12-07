package sokoban;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class PantallaMensajeFinal extends Pantalla {
    private static final Color MARRON = new Color(96, 58, 24);
    private static final int IMG_ANCHO = 1536;
    private static final int IMG_ALTO = 1024;

    private final JLabel titulo;
    private final JLabel detalle;
    private final JButton mapa;
    private final JButton menu;

    public PantallaMensajeFinal(VentanaPrincipal ventana) {
        super(ventana, "final");
        setLayout(null);
        this.titulo = new JLabel("", SwingConstants.CENTER);
        this.titulo.setFont(Fuentes.deNegrita(40));
        this.titulo.setForeground(MARRON);
        this.detalle = new JLabel("", SwingConstants.CENTER);
        this.detalle.setFont(Fuentes.de(21));
        this.detalle.setForeground(new Color(120, 78, 40));
        this.mapa = Estilos.boton("");
        this.menu = Estilos.botonSecundario("");
        this.mapa.setFont(Fuentes.deNegrita(18));
        this.menu.setFont(Fuentes.deNegrita(18));

        add(titulo);
        add(detalle);
        add(mapa);
        add(menu);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reposicionar();
            }
        });
        mapa.addActionListener(e -> ventana.irAlMapa());
        menu.addActionListener(e -> ventana.reemplazarMenu());
    }

    @Override
    public void mostrar() {
        super.mostrar();
        reposicionar();
    }

    @Override
    public void refrescar() {
        titulo.setText(t("Mochi consiguió todas las bananas!", "Mochi got all the bananas!"));
        detalle.setText(t("Completaste los 5 niveles y reuniste los 5 tokens.",
                "You completed all 5 levels and collected the 5 tokens."));
        mapa.setText(t("Mapa", "Map"));
        menu.setText(t("Menú", "Menu"));
        reposicionar();
        repaint();
    }

    private void reposicionar() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        double escala = Math.min((double) getWidth() / IMG_ANCHO, (double) getHeight() / IMG_ALTO);
        double anchoDibujo = IMG_ANCHO * escala;
        double altoDibujo = IMG_ALTO * escala;
        double offsetX = (getWidth() - anchoDibujo) / 2.0;
        double offsetY = (getHeight() - altoDibujo) / 2.0;

        titulo.setBounds(ex(160, escala, offsetX), ey(452, escala, offsetY), tam(1216, escala), 60);
        detalle.setBounds(ex(160, escala, offsetX), ey(542, escala, offsetY), tam(1216, escala), 40);

        int anchoBoton = tam(280, escala);
        int altoBoton = tam(78, escala);
        int separacion = tam(60, escala);
        int total = anchoBoton * 2 + separacion;
        int x = ex(768, escala, offsetX) - total / 2;
        int y = ey(622, escala, offsetY);
        mapa.setBounds(x, y, anchoBoton, altoBoton);
        menu.setBounds(x + anchoBoton + separacion, y, anchoBoton, altoBoton);
    }

    private int ex(double imagenX, double escala, double offsetX) {
        return (int) Math.round(offsetX + imagenX * escala);
    }

    private int ey(double imagenY, double escala, double offsetY) {
        return (int) Math.round(offsetY + imagenY * escala);
    }

    private int tam(double imagen, double escala) {
        return (int) Math.round(imagen * escala);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ImageIcon fondo = RecursosVisuales.icono("pop_result.png");
        if (fondo == null) {
            fondo = RecursosVisuales.icono("p_menu.png");
        }
        if (fondo != null) {
            RecursosVisuales.pintarFondo(g2, fondo.getImage(), getWidth(), getHeight());
        } else {
            g2.setColor(Estilos.FONDO);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
    }
}
