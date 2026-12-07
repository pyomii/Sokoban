package sokoban;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class PantallaResultado extends Pantalla {
    private static final Color MARRON = new Color(96, 58, 24);
    private static final int IMG_ANCHO = 1536;
    private static final int IMG_ALTO = 1024;
    private static final int[][] CONFETI = {
        {300, 405}, {348, 700}, {1240, 420}, {1196, 702}, {430, 398}, {1140, 742},
        {520, 738}, {1000, 398}, {756, 392}, {884, 742}, {262, 520}, {1288, 566},
        {610, 400}, {952, 744}, {320, 640}, {1220, 640}
    };
    private static final Color[] CONFETI_COLORES = {
        new Color(245, 166, 35), new Color(64, 170, 110), new Color(220, 92, 92),
        new Color(90, 140, 220), new Color(240, 130, 190)
    };

    private final ResultadoNivel resultado;
    private final JLabel titulo;
    private final JLabel subtitulo;
    private final JLabel lineaMovimientos;
    private final JLabel lineaTiempo;
    private final JLabel lineaPuntaje;
    private final JLabel lineaFallos;
    private final JLabel lineaCajas;
    private final JButton accion;
    private final JButton mapa;
    private double escala;

    public PantallaResultado(VentanaPrincipal ventana, ResultadoNivel resultado) {
        super(ventana, "resultado");
        this.resultado = resultado;
        setLayout(null);
        this.titulo = new EtiquetaSombra(SwingConstants.CENTER);
        this.titulo.setForeground(new Color(110, 62, 20));
        this.subtitulo = new JLabel("", SwingConstants.CENTER);
        this.subtitulo.setForeground(new Color(120, 78, 40));
        this.lineaMovimientos = crearLinea();
        this.lineaTiempo = crearLinea();
        this.lineaPuntaje = crearLinea();
        this.lineaFallos = crearLinea();
        this.lineaCajas = crearLinea();
        this.accion = Estilos.botonTexto("", MARRON, 30);
        this.mapa = Estilos.botonTexto("", new Color(255, 248, 225), 20);

        add(titulo);
        add(subtitulo);
        add(lineaMovimientos);
        add(lineaTiempo);
        add(lineaPuntaje);
        add(lineaFallos);
        add(lineaCajas);
        add(accion);
        add(mapa);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reposicionar();
            }
        });
        accion.addActionListener(e -> accionar());
        mapa.addActionListener(e -> ventana.volverAlMapa());
    }

    private JLabel crearLinea() {
        JLabel etiqueta = new JLabel("", SwingConstants.CENTER);
        etiqueta.setForeground(MARRON);
        return etiqueta;
    }

    @Override
    public void refrescar() {
        if (resultado.victoria) {
            titulo.setText(t("Nivel completado!", "Level cleared!"));
            titulo.setForeground(new Color(110, 62, 20));
            subtitulo.setText(t("Nivel ", "Level ") + resultado.nivel + "/" + Niveles.total()
                    + " - " + resultado.nombreNivel);
            subtitulo.setForeground(new Color(120, 78, 40));
        } else {
            titulo.setText(t("Partida terminada", "Game over"));
            titulo.setForeground(new Color(130, 38, 24));
            if (resultado.tiempoRestante <= 0) {
                subtitulo.setText(t("Se agoto el tiempo", "Time ran out"));
            } else {
                subtitulo.setText(t("Te quedaste sin vidas", "You ran out of lives"));
            }
            subtitulo.setForeground(new Color(150, 92, 54));
        }
        lineaMovimientos.setText(t("Movimientos: ", "Moves: ") + resultado.movimientos);
        lineaTiempo.setText(t("Tiempo: ", "Time: ") + resultado.tiempoNivel + "s");
        lineaPuntaje.setText(t("Puntaje: ", "Score: ")
                + (resultado.victoria ? resultado.puntajeNivel : 0));
        lineaFallos.setText(t("Fallos: ", "Mistakes: ") + resultado.fallosNivel);
        lineaCajas.setText(t("Cajas en objetivo: ", "Boxes on target: ")
                + resultado.cajasEnObjetivo + "/" + resultado.totalCajas);
        if (!resultado.victoria) {
            accion.setText(t("Reintentar", "Try again"));
        } else if (resultado.nivel < Niveles.total()) {
            accion.setText(t("Siguiente nivel", "Next level"));
        } else {
            accion.setText(t("Continuar", "Continue"));
        }
        mapa.setText(t("Mapa", "Map"));
        reposicionar();
        repaint();
    }

    private void accionar() {
        if (!resultado.victoria) {
            ventana.jugarNivel(resultado.nivel, false);
        } else if (resultado.nivel < Niveles.total()) {
            ventana.jugarNivel(resultado.nivel + 1, false);
        } else {
            ventana.mostrarComicFinal();
        }
    }

    private void reposicionar() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        escala = Math.min((double) getWidth() / IMG_ANCHO, (double) getHeight() / IMG_ALTO);
        double anchoDibujo = IMG_ANCHO * escala;
        double altoDibujo = IMG_ALTO * escala;
        double offsetX = (getWidth() - anchoDibujo) / 2.0;
        double offsetY = (getHeight() - altoDibujo) / 2.0;

        titulo.setFont(Fuentes.deNegrita(tamano(46, escala)));
        subtitulo.setFont(Fuentes.de(tamano(25, escala)));
        lineaMovimientos.setFont(Fuentes.deNegrita(tamano(23, escala)));
        lineaTiempo.setFont(Fuentes.deNegrita(tamano(23, escala)));
        lineaPuntaje.setFont(Fuentes.deNegrita(tamano(23, escala)));
        lineaFallos.setFont(Fuentes.deNegrita(tamano(23, escala)));
        lineaCajas.setFont(Fuentes.deNegrita(tamano(24, escala)));
        accion.setFont(Fuentes.deNegrita(tamano(34, escala)));
        mapa.setFont(Fuentes.deNegrita(tamano(22, escala)));

        titulo.setBounds(ex(215, escala, offsetX), ey(384, escala, offsetY), tam(1106, escala), tam(78, escala));
        subtitulo.setBounds(ex(215, escala, offsetX), ey(458, escala, offsetY), tam(1106, escala), tam(44, escala));
        lineaMovimientos.setBounds(ex(250, escala, offsetX), ey(548, escala, offsetY), tam(486, escala), tam(50, escala));
        lineaTiempo.setBounds(ex(800, escala, offsetX), ey(548, escala, offsetY), tam(486, escala), tam(50, escala));
        lineaPuntaje.setBounds(ex(250, escala, offsetX), ey(608, escala, offsetY), tam(486, escala), tam(50, escala));
        lineaFallos.setBounds(ex(800, escala, offsetX), ey(608, escala, offsetY), tam(486, escala), tam(50, escala));
        lineaCajas.setBounds(ex(398, escala, offsetX), ey(668, escala, offsetY), tam(740, escala), tam(50, escala));
        accion.setBounds(ex(540, escala, offsetX), ey(790, escala, offsetY), tam(460, escala), tam(105, escala));
        mapa.setBounds(ex(40, escala, offsetX), ey(28, escala, offsetY), tam(170, escala), tam(48, escala));
    }

    private int tamano(int valor, double escala) {
        return Math.max(11, (int) Math.round(valor * escala));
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
        if (fondo != null) {
            Image imagen = fondo.getImage();
            RecursosVisuales.pintarFondo(g2, imagen, getWidth(), getHeight());
        }
        if (resultado != null) {
            if (resultado.victoria) {
                dibujarBrillo(g2);
            } else {
                dibujarTinte(g2);
            }
            dibujarChips(g2);
            dibujarEstrellas(g2);
            if (resultado.victoria) {
                dibujarConfeti(g2);
            }
        }
        g2.dispose();
    }

    private void dibujarBrillo(Graphics2D g2) {
        float cx = (float) getWidth() / 2f;
        float cy = (float) (getHeight() / 2.0 - getHeight() * 0.08);
        float radio = (float) (getWidth() * 0.28);
        if (radio <= 0) {
            return;
        }
        RadialGradientPaint brillo = new RadialGradientPaint(new Point2D.Float(cx, cy), radio,
                new float[]{0f, 1f}, new Color[]{new Color(255, 214, 90, 105), new Color(255, 214, 90, 0)});
        g2.setPaint(brillo);
        g2.fill(new Ellipse2D.Float(cx - radio, cy - radio, radio * 2, radio * 2));
    }

    private void dibujarTinte(Graphics2D g2) {
        double offsetX = (getWidth() - IMG_ANCHO * escala) / 2.0;
        double offsetY = (getHeight() - IMG_ALTO * escala) / 2.0;
        g2.setColor(new Color(42, 54, 82, 45));
        g2.fillRoundRect(ex(246, escala, offsetX), ey(380, escala, offsetY),
                tam(1044, escala), tam(356, escala), tam(90, escala), tam(90, escala));
    }

    private void dibujarChips(Graphics2D g2) {
        for (JLabel etiqueta : new JLabel[]{lineaMovimientos, lineaTiempo, lineaPuntaje, lineaFallos, lineaCajas}) {
            int x = etiqueta.getX();
            int y = etiqueta.getY();
            int ancho = etiqueta.getWidth();
            int alto = etiqueta.getHeight();
            if (ancho <= 0 || alto <= 0) {
                continue;
            }
            int radio = Math.max(12, (int) Math.round(26 * escala));
            int desplazamiento = Math.max(2, (int) Math.round(4 * escala));
            g2.setColor(new Color(70, 40, 14, 45));
            g2.fillRoundRect(x + desplazamiento, y + desplazamiento, ancho, alto, radio, radio);
            g2.setColor(new Color(255, 250, 235, 205));
            g2.fillRoundRect(x, y, ancho, alto, radio, radio);
            g2.setColor(new Color(148, 98, 48, 170));
            g2.setStroke(new BasicStroke(Math.max(1f, (float) (2 * escala))));
            g2.drawRoundRect(x, y, ancho, alto, radio, radio);
        }
    }

    private void dibujarEstrellas(Graphics2D g2) {
        double offsetX = (getWidth() - IMG_ANCHO * escala) / 2.0;
        double offsetY = (getHeight() - IMG_ALTO * escala) / 2.0;
        int cx = ex(768, escala, offsetX);
        int cy = ey(520, escala, offsetY);
        int radio = Math.max(8, (int) Math.round(15 * escala));
        int separacion = Math.max(20, (int) Math.round(46 * escala));
        Color color = resultado.victoria ? new Color(255, 200, 60) : new Color(158, 148, 134);
        for (int i = -1; i <= 1; i++) {
            dibujarEstrella(g2, cx + i * separacion, cy, radio, color);
        }
    }

    private void dibujarEstrella(Graphics2D g2, int cx, int cy, int radio, Color color) {
        Path2D estrella = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double angulo = -Math.PI / 2 + i * Math.PI / 5;
            double r = (i % 2 == 0) ? radio : radio * 0.45;
            double x = cx + Math.cos(angulo) * r;
            double y = cy + Math.sin(angulo) * r;
            if (i == 0) {
                estrella.moveTo(x, y);
            } else {
                estrella.lineTo(x, y);
            }
        }
        estrella.closePath();
        g2.setColor(new Color(70, 40, 14, 60));
        g2.translate(1, 2);
        g2.fill(estrella);
        g2.translate(-1, -2);
        g2.setColor(color);
        g2.fill(estrella);
        g2.setColor(new Color(120, 70, 20, 190));
        g2.setStroke(new BasicStroke(Math.max(1f, (float) escala)));
        g2.draw(estrella);
    }

    private void dibujarConfeti(Graphics2D g2) {
        double offsetX = (getWidth() - IMG_ANCHO * escala) / 2.0;
        double offsetY = (getHeight() - IMG_ALTO * escala) / 2.0;
        for (int i = 0; i < CONFETI.length; i++) {
            int x = ex(CONFETI[i][0], escala, offsetX);
            int y = ey(CONFETI[i][1], escala, offsetY);
            int ancho = Math.max(3, (int) Math.round((6 + (i % 3) * 3) * escala));
            int alto = Math.max(3, (int) Math.round((6 + (i % 2) * 3) * escala));
            g2.setColor(CONFETI_COLORES[i % CONFETI_COLORES.length]);
            if (i % 2 == 0) {
                g2.fillRoundRect(x, y, ancho, alto, 4, 4);
            } else {
                g2.fillOval(x, y, ancho, alto);
            }
        }
    }
}
