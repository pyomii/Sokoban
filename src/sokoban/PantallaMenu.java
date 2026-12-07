package sokoban;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Menu principal.
 *
 * Muestra el perfil del jugador (nombre, avatar, ultima sesion y puntaje), un
 * resumen del ranking y las cinco acciones pedidas por el proyecto: jugar,
 * configuracion, estadisticas y ranking, cerrar sesion y salir de la
 * aplicacion. Todas las acciones se dibujan centradas sobre los carteles del
 * fondo p_menu.png.
 */
public class PantallaMenu extends Pantalla {
    private static final int IMG_ANCHO = 1672;
    private static final int IMG_ALTO = 941;
    private static final int FILAS_RANKING = 5;

    private final JLabel nombre;
    private final JLabel usuario;
    private final JLabel ultimaSesion;
    private final JLabel puntaje;
    private final JLabel etiquetaRanking;
    private final AvatarPanel avatar;
    private final JPanel ranking;
    private final JLabel[] rankingAvatares;
    private final JLabel[] rankingNombres;
    private final JLabel[] rankingPuntos;
    private final JButton jugar;
    private final JButton configuracion;
    private final JButton estadisticas;
    private final JButton cerrarSesion;
    private final JButton salir;

    public PantallaMenu(VentanaPrincipal ventana) {
        super(ventana, "menu");
        setFondo("p_menu.png", 0);
        setLayout(null);
        this.nombre = Estilos.etiqueta("");
        this.nombre.setFont(Fuentes.deNegrita(27));
        this.nombre.setForeground(new Color(70, 40, 16));
        this.usuario = Estilos.etiqueta("");
        this.usuario.setFont(Fuentes.de(19));
        this.usuario.setForeground(new Color(112, 76, 44));
        this.ultimaSesion = Estilos.etiqueta("");
        this.ultimaSesion.setFont(Fuentes.de(17));
        this.ultimaSesion.setForeground(new Color(112, 76, 44));
        this.puntaje = Estilos.etiqueta("");
        this.puntaje.setFont(Fuentes.deNegrita(20));
        this.puntaje.setForeground(new Color(168, 92, 20));
        this.etiquetaRanking = new JLabel("", JLabel.CENTER);
        etiquetaRanking.setFont(Fuentes.deNegrita(21));
        etiquetaRanking.setForeground(Estilos.CREMA_TEXTO);
        this.avatar = new AvatarPanel("av1", 236);
        this.ranking = new JPanel(new GridLayout(FILAS_RANKING, 1, 0, 1));
        ranking.setOpaque(false);
        this.rankingAvatares = new JLabel[FILAS_RANKING];
        this.rankingNombres = new JLabel[FILAS_RANKING];
        this.rankingPuntos = new JLabel[FILAS_RANKING];
        for (int i = 0; i < FILAS_RANKING; i++) {
            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setOpaque(false);
            JLabel icono = new JLabel();
            JLabel texto = new JLabel();
            JLabel puntos = new JLabel("", SwingConstants.RIGHT);
            texto.setFont(Fuentes.de(15));
            texto.setForeground(new Color(84, 50, 22));
            puntos.setFont(Fuentes.deNegrita(16));
            puntos.setForeground(new Color(160, 88, 18));
            fila.add(icono, BorderLayout.WEST);
            fila.add(texto, BorderLayout.CENTER);
            fila.add(puntos, BorderLayout.EAST);
            ranking.add(fila);
            rankingAvatares[i] = icono;
            rankingNombres[i] = texto;
            rankingPuntos[i] = puntos;
        }
        this.jugar = Estilos.botonTexto("", new Color(70, 40, 16), 23);
        this.configuracion = Estilos.botonTexto("", Estilos.CREMA_TEXTO, 23);
        this.estadisticas = Estilos.botonTexto("", Estilos.CREMA_TEXTO, 23);
        this.cerrarSesion = Estilos.botonTexto("", Estilos.CREMA_TEXTO, 23);
        this.salir = Estilos.botonTexto("", Estilos.CREMA_TEXTO, 23);

        add(avatar);
        add(nombre);
        add(usuario);
        add(ultimaSesion);
        add(puntaje);
        add(etiquetaRanking);
        add(ranking);
        add(jugar);
        add(configuracion);
        add(estadisticas);
        add(cerrarSesion);
        add(salir);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reposicionar();
            }
        });
        jugar.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.iniciarJuegoDesdeMenu();
        });
        configuracion.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.irAConfiguracion();
        });
        estadisticas.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.irAEstadisticas();
        });
        cerrarSesion.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.cerrarSesion();
        });
        salir.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.salir();
        });
    }

    @Override
    public void refrescar() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        nombre.setText(actual.getNombreCompleto());
        usuario.setText("@" + actual.getNombreUsuario());
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(actual.getUltimaSesion()));
        ultimaSesion.setText(t("Última sesión: ", "Last session: ") + fecha);
        puntaje.setText(t("Puntaje: ", "Score: ") + actual.getPuntajeGeneral());
        avatar.setAvatarId(actual.getAvatarId());
        etiquetaRanking.setText(t("Ranking", "Ranking"));
        jugar.setText(t("Jugar", "Play"));
        configuracion.setText(t("Configuración", "Settings"));
        estadisticas.setText(t("Estadísticas y ranking", "Stats and ranking"));
        cerrarSesion.setText(t("Cerrar sesión", "Log out"));
        salir.setText(t("Salir", "Exit"));
        jugar.setToolTipText(t("Nueva partida, continuar o eliminar una ranura",
                "New game, continue or delete a slot"));
        configuracion.setToolTipText(t("Avatar, datos personales, audio e idioma",
                "Avatar, personal data, audio and language"));
        estadisticas.setToolTipText(t("Tu historial y los mejores jugadores",
                "Your history and the best players"));
        cerrarSesion.setToolTipText(t("Guardar el estado actual y volver al inicio de sesión",
                "Save the current state and return to the login screen"));
        salir.setToolTipText(t("Cerrar la aplicación", "Close the application"));
        actualizarRanking();
        reposicionar();
    }

    private void actualizarRanking() {
        List<Usuario> usuarios = GestorUsuarios.listarOrdenadosPorPuntaje();
        for (int i = 0; i < FILAS_RANKING; i++) {
            if (i < usuarios.size()) {
                Usuario u = usuarios.get(i);
                rankingAvatares[i].setIcon(RecursosVisuales.iconoSinFondo(u.getAvatarId() + ".png", 20, 20));
                rankingNombres[i].setText((i + 1) + ". " + u.getNombreUsuario());
                rankingPuntos[i].setText(u.getPuntajeGeneral() + " pts");
            } else {
                rankingAvatares[i].setIcon(null);
                rankingNombres[i].setText(i == 0 ? t("Todavía no hay jugadores", "There are no players yet") : "");
                rankingPuntos[i].setText("");
            }
        }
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

        int lado = tam(234, escala);
        avatar.setBounds(ex(258, escala, offsetX) - lado / 2, ey(328, escala, offsetY) - lado / 2, lado, lado);

        nombre.setBounds(ex(400, escala, offsetX), ey(232, escala, offsetY), tam(450, escala), tam(46, escala));
        usuario.setBounds(ex(402, escala, offsetX), ey(286, escala, offsetY), tam(450, escala), tam(36, escala));
        ultimaSesion.setBounds(ex(402, escala, offsetX), ey(330, escala, offsetY), tam(460, escala), tam(34, escala));
        puntaje.setBounds(ex(402, escala, offsetX), ey(376, escala, offsetY), tam(450, escala), tam(38, escala));

        etiquetaRanking.setBounds(ex(150, escala, offsetX), ey(496, escala, offsetY), tam(630, escala), tam(52, escala));
        ranking.setBounds(ex(145, escala, offsetX), ey(570, escala, offsetY), tam(695, escala), tam(184, escala));

        int bx = ex(981, escala, offsetX);
        int bw = tam(603, escala);
        // Cada boton ocupa el interior de su cartel de madera en p_menu.png.
        jugar.setBounds(bx, ey(207, escala, offsetY), bw, tam(120, escala));
        configuracion.setBounds(bx, ey(368, escala, offsetY), bw, tam(112, escala));
        estadisticas.setBounds(bx, ey(505, escala, offsetY), bw, tam(107, escala));
        cerrarSesion.setBounds(bx, ey(637, escala, offsetY), bw, tam(106, escala));
        salir.setBounds(bx, ey(769, escala, offsetY), bw, tam(106, escala));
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
}
