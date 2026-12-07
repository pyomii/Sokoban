package sokoban;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Selector de las tres ranuras de guardado independientes de cada usuario.
 */
public class PantallaPartidas extends Pantalla {
    private static final int IMG_ANCHO = 1672;
    private static final int IMG_ALTO = 941;
    private static final Color MARRON = new Color(86, 50, 20);
    private static final Color CREMA = new Color(255, 248, 226);
    private static final int[] CARD_X = {121, 621, 1121};
    private static final int CARD_Y = 228;
    private static final int CARD_W = 430;
    private static final int CARD_H = 510;

    private final JLabel titulo;
    private final JLabel subtitulo;
    private final JLabel mensaje;
    private final JButton volver;
    private final JButton nueva;
    private final JLabel[] titulosRanura;
    private final JLabel[] detalles;
    private final JButton[] acciones;
    private final JButton[] eliminar;
    private final boolean[] ocupadas;
    private final boolean[] confirmandoBorrado;

    public PantallaPartidas(VentanaPrincipal ventana) {
        super(ventana, "partidas");
        setFondo("bg.PNG", 45);
        setLayout(null);
        this.titulo = new EtiquetaSombra(SwingConstants.CENTER);
        this.titulo.setForeground(CREMA);
        this.subtitulo = new EtiquetaSombra(SwingConstants.CENTER);
        this.subtitulo.setForeground(new Color(255, 238, 195));
        this.mensaje = new EtiquetaSombra(SwingConstants.CENTER);
        this.mensaje.setForeground(new Color(255, 226, 170));
        this.volver = Estilos.botonTexto("", CREMA, 18);
        this.nueva = Estilos.botonTexto("", MARRON, 22);
        this.titulosRanura = new JLabel[ArchivosSokoban.MAX_RANURAS];
        this.detalles = new JLabel[ArchivosSokoban.MAX_RANURAS];
        this.acciones = new JButton[ArchivosSokoban.MAX_RANURAS];
        this.eliminar = new JButton[ArchivosSokoban.MAX_RANURAS];
        this.ocupadas = new boolean[ArchivosSokoban.MAX_RANURAS];
        this.confirmandoBorrado = new boolean[ArchivosSokoban.MAX_RANURAS];

        add(titulo);
        add(subtitulo);
        add(mensaje);
        add(volver);
        add(nueva);
        for (int i = 0; i < ArchivosSokoban.MAX_RANURAS; i++) {
            final int ranura = i + 1;
            JLabel nombre = new JLabel("", SwingConstants.CENTER);
            nombre.setFont(Fuentes.deNegrita(24));
            nombre.setForeground(MARRON);
            JLabel detalle = new JLabel("", SwingConstants.CENTER);
            detalle.setFont(Fuentes.de(16));
            detalle.setForeground(new Color(112, 74, 38));
            detalle.setVerticalAlignment(SwingConstants.TOP);
            JButton accion = Estilos.botonTexto("", MARRON, 19);
            JButton borrar = Estilos.botonTexto("", new Color(146, 42, 32), 16);
            accion.addActionListener(e -> {
                Sonido.efecto("click");
                accionar(ranura);
            });
            borrar.addActionListener(e -> {
                Sonido.efecto("click");
                borrar(ranura);
            });
            titulosRanura[i] = nombre;
            detalles[i] = detalle;
            acciones[i] = accion;
            eliminar[i] = borrar;
            add(nombre);
            add(detalle);
            add(accion);
            add(borrar);
        }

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
        nueva.addActionListener(e -> {
            Sonido.efecto("click");
            crearEnRanuraLibre();
        });
    }

    @Override
    public void refrescar() {
        titulo.setText(t("Tus partidas", "Your games"));
        subtitulo.setText(t("Elige una ranura para continuar o empieza una nueva",
                "Choose a slot to continue or start a new game"));
        volver.setText(t("Volver", "Back"));
        nueva.setText(t("Nueva partida", "New game"));
        mensaje.setText("");
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        Partida[] partidas = ArchivosSokoban.cargarTodas(
                GestorUsuarios.carpetaPartida(actual.getNombreUsuario()));
        for (int i = 0; i < ArchivosSokoban.MAX_RANURAS; i++) {
            confirmandoBorrado[i] = false;
            Partida partida = partidas[i];
            ocupadas[i] = partida != null;
            titulosRanura[i].setText(t("Ranura ", "Slot ") + (i + 1));
            acciones[i].setText(ocupadas[i] ? t("Continuar", "Continue") : t("Crear partida", "Create game"));
            eliminar[i].setText(t("Eliminar", "Delete"));
            eliminar[i].setVisible(ocupadas[i]);
            if (!ocupadas[i]) {
                detalles[i].setText("<html><div style='text-align:center;'>"
                        + t("Ranura vacía", "Empty slot") + "</div></html>");
            } else {
                String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm")
                        .format(new Date(partida.getFechaGuardado()));
                String tiempo = formatearTiempo(partida.getTiempoJugado());
                detalles[i].setText("<html><div style='text-align:center;'>"
                        + t("Nivel ", "Level ") + partida.getNivelActual() + "/" + Niveles.total()
                        + "<br>" + t("Puntaje: ", "Score: ") + partida.getPuntaje()
                        + "<br>" + t("Tiempo: ", "Time: ") + tiempo
                        + "<br>" + t("Guardada: ", "Saved: ") + fecha
                        + "<br>" + t("Progreso: ", "Progress: ") + partida.getPorcentajeCompletado() + "%"
                        + "</div></html>");
            }
        }
        reposicionar();
    }

    public void mostrarError(String texto) {
        mensaje.setText(texto);
        mensaje.setForeground(new Color(255, 196, 166));
    }

    private void crearEnRanuraLibre() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        int libre = ArchivosSokoban.primerSlotLibre(
                GestorUsuarios.carpetaPartida(actual.getNombreUsuario()));
        if (libre < 1) {
            mensaje.setForeground(new Color(255, 196, 166));
            mensaje.setText(t("Las 3 ranuras están ocupadas. Elimina una partida para crear otra.",
                    "All 3 slots are full. Delete a game to create another."));
            for (JButton boton : eliminar) {
                boton.setForeground(new Color(126, 24, 18));
            }
            return;
        }
        ventana.nuevaPartida(libre);
    }

    private void accionar(int ranura) {
        if (ocupadas[ranura - 1]) {
            ventana.continuarPartida(ranura);
        } else {
            ventana.nuevaPartida(ranura);
        }
    }

    private void borrar(int ranura) {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        int indice = ranura - 1;
        if (!confirmandoBorrado[indice]) {
            confirmandoBorrado[indice] = true;
            eliminar[indice].setText(t("Confirmar borrado", "Confirm delete"));
            mensaje.setForeground(new Color(255, 226, 170));
            mensaje.setText(t("Pulsa de nuevo para borrar la ranura ", "Press again to delete slot ")
                    + ranura);
            return;
        }
        ArchivosSokoban.eliminar(GestorUsuarios.carpetaPartida(actual.getNombreUsuario()), ranura);
        mensaje.setText(t("Ranura eliminada", "Slot deleted"));
        refrescar();
    }

    private String formatearTiempo(long segundos) {
        long total = Math.max(0, segundos);
        long horas = total / 3600;
        long minutos = (total % 3600) / 60;
        long seg = total % 60;
        if (horas > 0) {
            return String.format("%dh %02dm", horas, minutos);
        }
        return String.format("%dm %02ds", minutos, seg);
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

        titulo.setFont(Fuentes.deNegrita(tam(40, escala)));
        subtitulo.setFont(Fuentes.de(tam(19, escala)));
        mensaje.setFont(Fuentes.de(tam(17, escala)));
        titulo.setBounds(ex(300, escala, offsetX), ey(54, escala, offsetY), tam(1072, escala), tam(70, escala));
        subtitulo.setBounds(ex(250, escala, offsetX), ey(128, escala, offsetY), tam(1172, escala), tam(40, escala));
        volver.setBounds(ex(70, escala, offsetX), ey(38, escala, offsetY), tam(180, escala), tam(56, escala));
        nueva.setBounds(ex(621, escala, offsetX), ey(786, escala, offsetY), tam(430, escala), tam(66, escala));
        mensaje.setBounds(ex(220, escala, offsetX), ey(872, escala, offsetY), tam(1232, escala), tam(42, escala));

        for (int i = 0; i < ArchivosSokoban.MAX_RANURAS; i++) {
            int x = ex(CARD_X[i], escala, offsetX);
            int y = ey(CARD_Y, escala, offsetY);
            int w = tam(CARD_W, escala);
            int h = tam(CARD_H, escala);
            titulosRanura[i].setFont(Fuentes.deNegrita(tam(25, escala)));
            titulosRanura[i].setBounds(x, y + tam(28, escala), w, tam(44, escala));
            detalles[i].setFont(Fuentes.de(tam(17, escala)));
            detalles[i].setBounds(x + tam(18, escala), y + tam(92, escala), w - tam(36, escala), tam(190, escala));
            acciones[i].setFont(Fuentes.deNegrita(tam(20, escala)));
            acciones[i].setBounds(x + tam(58, escala), y + tam(346, escala), w - tam(116, escala), tam(54, escala));
            eliminar[i].setFont(Fuentes.deNegrita(tam(16, escala)));
            eliminar[i].setBounds(x + tam(58, escala), y + tam(424, escala), w - tam(116, escala), tam(40, escala));
        }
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
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        double escala = Math.max((double) getWidth() / IMG_ANCHO, (double) getHeight() / IMG_ALTO);
        double anchoDibujo = IMG_ANCHO * escala;
        double altoDibujo = IMG_ALTO * escala;
        double offsetX = (getWidth() - anchoDibujo) / 2.0;
        double offsetY = (getHeight() - altoDibujo) / 2.0;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < ArchivosSokoban.MAX_RANURAS; i++) {
            int x = ex(CARD_X[i], escala, offsetX);
            int y = ey(CARD_Y, escala, offsetY);
            int w = tam(CARD_W, escala);
            int h = tam(CARD_H, escala);
            int radio = Math.max(16, tam(32, escala));
            g2.setColor(new Color(60, 38, 18, 70));
            g2.fillRoundRect(x + tam(8, escala), y + tam(10, escala), w, h, radio, radio);
            g2.setColor(new Color(255, 249, 232, 232));
            g2.fillRoundRect(x, y, w, h, radio, radio);
            g2.setColor(new Color(176, 128, 72, 220));
            g2.setStroke(new BasicStroke(Math.max(1f, (float) tam(3, escala))));
            g2.drawRoundRect(x, y, w, h, radio, radio);
            g2.setColor(ocupadas[i] ? new Color(96, 160, 92) : new Color(196, 164, 110));
            g2.fillRoundRect(x + tam(158, escala), y + tam(14, escala),
                    w - tam(316, escala), tam(8, escala), tam(8, escala), tam(8, escala));
        }
        g2.dispose();
    }
}
