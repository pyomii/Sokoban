package sokoban;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Mapa de niveles de la ranura activa.
 *
 * Cada nivel muestra su estado (bloqueado, disponible o completado) y, si ya
 * fue superado, el puntaje y las estrellas obtenidas. Solo el primer nivel
 * esta disponible al comenzar y el resto se desbloquea en orden.
 */
public class PantallaMapa extends Pantalla {
    private static final int IMG_ANCHO = 1672;
    private static final int IMG_ALTO = 941;
    private static final Color CREMA = new Color(255, 248, 225);

    private final JLabel titulo;
    private final JLabel usuario;
    private final JLabel mensaje;
    private final JButton volver;
    private final JButton partidas;
    private final PanelMapa panelMapa;

    public PantallaMapa(VentanaPrincipal ventana) {
        super(ventana, "mapa");
        setFondo("p_niveles.png", 0);
        setLayout(null);
        this.titulo = new JLabel("", JLabel.CENTER);
        this.titulo.setFont(Fuentes.deNegrita(27));
        this.titulo.setForeground(new Color(80, 46, 18));
        this.usuario = new EtiquetaSombra(JLabel.RIGHT);
        this.usuario.setFont(Fuentes.deNegrita(20));
        this.usuario.setForeground(CREMA);
        this.mensaje = new EtiquetaSombra(JLabel.CENTER);
        this.mensaje.setFont(Fuentes.de(17));
        this.mensaje.setForeground(CREMA);
        this.volver = Estilos.botonTexto("", new Color(80, 46, 18), 15);
        this.partidas = Estilos.botonTexto("", new Color(80, 46, 18), 17);
        this.panelMapa = new PanelMapa();

        add(panelMapa);
        add(titulo);
        add(usuario);
        add(mensaje);
        add(volver);
        add(partidas);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reposicionar();
            }
        });
        volver.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.atras();
        });
        partidas.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.mostrarPartidas();
        });
    }

    @Override
    public void refrescar() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        titulo.setText(t("Mapa de niveles", "Level map"));
        volver.setText("");
        volver.setToolTipText(t("Volver", "Back"));
        partidas.setText(t("Partidas", "Games"));
        partidas.setToolTipText(t("Elegir otra ranura o empezar una partida nueva",
                "Choose another slot or start a new game"));
        usuario.setText("@" + actual.getNombreUsuario());
        Partida partida = ventana.getPartidaActual();
        if (partida == null) {
            partida = new Partida();
        }
        int desbloqueado = Math.max(1, Math.min(partida.getNivelDesbloqueado(), Niveles.total()));
        panelMapa.configurar(desbloqueado, partida.getCompletados(),
                partida.getPuntajesNivel(), partida.getEstrellasNivel());
        mensaje.setText(t("Completa un nivel para desbloquear el siguiente",
                "Complete a level to unlock the next one"));
        reposicionar();
    }

    private void reposicionar() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        double escala = Math.max((double) getWidth() / IMG_ANCHO, (double) getHeight() / IMG_ALTO);
        double anchoDibujo = IMG_ANCHO * escala;
        double altoDibujo = IMG_ALTO * escala;
        double offsetX = (getWidth() - anchoDibujo) / 2.0;
        double offsetY = (getHeight() - altoDibujo) / 2.0;

        panelMapa.setBounds(0, 0, getWidth(), getHeight());
        volver.setBounds(ex(48, escala, offsetX), ey(28, escala, offsetY), tam(185, escala), tam(158, escala));
        titulo.setBounds(ex(495, escala, offsetX), ey(82, escala, offsetY), tam(640, escala), tam(86, escala));
        usuario.setBounds(ex(1330, escala, offsetX), ey(18, escala, offsetY), tam(310, escala), tam(36, escala));
        partidas.setBounds(ex(1330, escala, offsetX), ey(58, escala, offsetY), tam(310, escala), tam(58, escala));
        mensaje.setBounds(ex(250, escala, offsetX), ey(876, escala, offsetY), tam(1170, escala), tam(46, escala));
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

    private class PanelMapa extends JPanel {
        private static final double[] CENTROS_X = {215.0 / IMG_ANCHO, 497.0 / IMG_ANCHO,
                765.0 / IMG_ANCHO, 1025.0 / IMG_ANCHO, 1285.0 / IMG_ANCHO};
        private static final double[] CENTROS_Y = {405.0 / IMG_ALTO, 463.0 / IMG_ALTO,
                526.0 / IMG_ALTO, 552.0 / IMG_ALTO, 567.0 / IMG_ALTO};

        private final JButton[] botones;
        private final boolean[] bloqueados;
        private final String[] detalles;
        private boolean[] completados = new boolean[0];
        private int[] puntajes = new int[0];
        private int[] estrellas = new int[0];
        private int desbloqueado;

        PanelMapa() {
            setOpaque(false);
            setLayout(null);
            botones = new JButton[Niveles.total()];
            bloqueados = new boolean[Niveles.total()];
            detalles = new String[Niveles.total()];
            for (int i = 0; i < botones.length; i++) {
                final int nivel = i + 1;
                JButton boton = new JButton();
                boton.setContentAreaFilled(false);
                boton.setBorderPainted(false);
                boton.setFocusPainted(false);
                boton.setOpaque(false);
                boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                boton.addActionListener(e -> activar(nivel));
                boton.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        mostrarDetalle(nivel);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        mostrarMensajeBase();
                    }
                });
                botones[i] = boton;
                add(boton);
            }
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    reposicionar();
                }
            });
        }

        void configurar(int desbloqueado, boolean[] completados, int[] puntajes, int[] estrellas) {
            this.desbloqueado = desbloqueado;
            this.completados = completados == null ? new boolean[0] : completados;
            this.puntajes = puntajes == null ? new int[0] : puntajes;
            this.estrellas = estrellas == null ? new int[0] : estrellas;
            for (int i = 0; i < botones.length; i++) {
                int nivel = i + 1;
                boolean completado = i < this.completados.length && this.completados[i];
                boolean bloqueado = nivel > desbloqueado;
                String nombre = Niveles.crear(nivel).getNombre(ventana.isIngles());
                String estado;
                if (bloqueado) {
                    estado = t("Bloqueado", "Locked");
                } else if (completado) {
                    int puntaje = i < this.puntajes.length ? this.puntajes[i] : 0;
                    int cantidad = i < this.estrellas.length ? this.estrellas[i] : 0;
                    estado = t("Completado", "Completed") + " (" + puntaje + " pts, "
                            + cantidad + "/3 " + t("estrellas", "stars") + ")";
                } else {
                    estado = t("Disponible", "Available");
                }
                bloqueados[i] = bloqueado;
                detalles[i] = t("Nivel ", "Level ") + nivel + " - " + nombre + " - " + estado;
                JButton boton = botones[i];
                boton.setText("");
                boton.setToolTipText(detalles[i]);
                boton.setEnabled(true);
            }
            reposicionar();
            repaint();
        }

        private void reposicionar() {
            java.awt.Component pantalla = SwingUtilities.getAncestorOfClass(Pantalla.class, this);
            int anchoTotal = getWidth();
            int altoTotal = getHeight();
            Point origen = new Point(0, 0);
            if (pantalla != null) {
                origen = SwingUtilities.convertPoint(this, 0, 0, pantalla);
                anchoTotal = pantalla.getWidth();
                altoTotal = pantalla.getHeight();
            }
            if (anchoTotal <= 0 || altoTotal <= 0) {
                return;
            }
            double escala = Math.max((double) anchoTotal / IMG_ANCHO, (double) altoTotal / IMG_ALTO);
            double dibujoAncho = IMG_ANCHO * escala;
            double dibujoAlto = IMG_ALTO * escala;
            double offsetX = (anchoTotal - dibujoAncho) / 2.0;
            double offsetY = (altoTotal - dibujoAlto) / 2.0;
            int lado = (int) Math.round(118 * escala);
            for (int i = 0; i < botones.length && i < CENTROS_X.length; i++) {
                int cx = (int) Math.round(offsetX + CENTROS_X[i] * dibujoAncho) - origen.x;
                int cy = (int) Math.round(offsetY + CENTROS_Y[i] * dibujoAlto) - origen.y;
                botones[i].setBounds(cx - lado / 2, cy - lado / 2, lado, lado);
            }
        }

        private double escala() {
            return Math.max((double) getWidth() / IMG_ANCHO, (double) getHeight() / IMG_ALTO);
        }

        private double offsetX(double escala) {
            return (getWidth() - IMG_ANCHO * escala) / 2.0;
        }

        private double offsetY(double escala) {
            return (getHeight() - IMG_ALTO * escala) / 2.0;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (desbloqueado <= 0) {
                return;
            }
            int ancho = getWidth();
            int alto = getHeight();
            if (ancho <= 0 || alto <= 0) {
                return;
            }
            double escala = escala();
            double offsetX = offsetX(escala);
            double offsetY = offsetY(escala);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            for (int i = 0; i < botones.length && i < CENTROS_X.length; i++) {
                int nivel = i + 1;
                int cx = (int) Math.round(offsetX + CENTROS_X[i] * IMG_ANCHO * escala);
                int cy = (int) Math.round(offsetY + CENTROS_Y[i] * IMG_ALTO * escala);
                boolean completado = i < completados.length && completados[i];
                if (nivel > desbloqueado) {
                    int lado = (int) Math.round(104 * escala);
                    ImageIcon icono = RecursosVisuales.iconoEscalado("lock.PNG", lado, lado);
                    if (icono != null) {
                        g2.drawImage(icono.getImage(), cx - lado / 2,
                                cy - lado / 2 - (int) Math.round(4 * escala), null);
                    }
                } else if (nivel == desbloqueado && !completado) {
                    int lado = (int) Math.round(230 * escala);
                    ImageIcon icono = RecursosVisuales.iconoEscalado("current.PNG", lado, lado);
                    if (icono != null) {
                        g2.drawImage(icono.getImage(), cx - (int) Math.round(0.597 * lado),
                                cy - (int) Math.round(0.653 * lado) + (int) Math.round(10 * escala), null);
                    }
                }
                dibujarNumero(g2, nivel, cx, cy, escala);
                if (!completado && nivel <= desbloqueado) {
                    dibujarEstrellas(g2, cx, cy + (int) Math.round(64 * escala), escala, 0);
                } else if (completado) {
                    int cantidad = i < estrellas.length ? estrellas[i] : 0;
                    dibujarEstrellas(g2, cx, cy + (int) Math.round(66 * escala), escala, cantidad);
                }
            }
            g2.dispose();
        }

        private void dibujarNumero(Graphics2D g2, int nivel, int cx, int cy, double escala) {
            String texto = String.valueOf(nivel);
            int tamano = Math.max(14, (int) Math.round(38 * escala));
            Font fuente = Fuentes.deNegrita(tamano);
            g2.setFont(fuente);
            int anchoTexto = g2.getFontMetrics().stringWidth(texto);
            int altoTexto = g2.getFontMetrics().getAscent();
            int x = cx - anchoTexto / 2;
            int y = cy + altoTexto / 3;
            int borde = Math.max(1, (int) Math.round(3 * escala));
            g2.setColor(new Color(50, 24, 8, 220));
            for (int dx = -borde; dx <= borde; dx += borde) {
                for (int dy = -borde; dy <= borde; dy += borde) {
                    if (dx != 0 || dy != 0) {
                        g2.drawString(texto, x + dx, y + dy);
                    }
                }
            }
            g2.setColor(CREMA);
            g2.drawString(texto, x, y);
        }

        private void dibujarEstrellas(Graphics2D g2, int cx, int cy, double escala, int cantidad) {
            int radio = Math.max(5, (int) Math.round(10 * escala));
            int separacion = Math.max(14, (int) Math.round(26 * escala));
            int inicio = cx - separacion;
            for (int i = 0; i < 3; i++) {
                Path2D estrella = crearEstrella(inicio + i * separacion, cy, radio);
                if (i < cantidad) {
                    g2.setColor(new Color(255, 212, 74));
                } else {
                    g2.setColor(new Color(70, 40, 16, 160));
                }
                g2.fill(estrella);
                g2.setColor(new Color(60, 32, 10, 210));
                g2.setStroke(new BasicStroke(Math.max(1f, (float) (1.2 * escala))));
                g2.draw(estrella);
            }
        }

        private Path2D crearEstrella(int cx, int cy, int radio) {
            Path2D camino = new Path2D.Double();
            for (int i = 0; i < 10; i++) {
                double angulo = -Math.PI / 2 + i * Math.PI / 5;
                double distancia = (i % 2 == 0) ? radio : radio * 0.45;
                double x = cx + Math.cos(angulo) * distancia;
                double y = cy + Math.sin(angulo) * distancia;
                if (i == 0) {
                    camino.moveTo(x, y);
                } else {
                    camino.lineTo(x, y);
                }
            }
            camino.closePath();
            return camino;
        }

        private void activar(int nivel) {
            int indice = nivel - 1;
            if (indice >= 0 && indice < bloqueados.length && bloqueados[indice]) {
                Sonido.efecto("fallo");
                mensaje.setText(t("Ese nivel está bloqueado", "That level is locked"));
                return;
            }
            Sonido.efecto("click");
            ventana.abrirNivel(nivel);
        }

        private void mostrarDetalle(int nivel) {
            int indice = nivel - 1;
            if (indice >= 0 && indice < detalles.length && detalles[indice] != null) {
                mensaje.setText(detalles[indice]);
            }
        }

        private void mostrarMensajeBase() {
            mensaje.setText(t("Completa un nivel para desbloquear el siguiente",
                    "Complete a level to unlock the next one"));
        }
    }
}
