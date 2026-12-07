package sokoban;

import java.awt.Color;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;

/**
 * Pantalla de estadisticas y ranking.
 *
 * La columna izquierda resume el historial acumulado del jugador y la ranura
 * activa. La columna derecha alterna entre el historial de las ultimas
 * partidas y el ranking de los mejores jugadores (hasta diez posiciones).
 */
public class PantallaEstadisticas extends Pantalla {
    private static final int IMG_ANCHO = 1672;
    private static final int IMG_ALTO = 941;
    private static final int FILAS_RESUMEN = 7;
    private static final int FILAS_LISTA = 10;
    private static final int RESUMEN_Y = 276;
    private static final int RESUMEN_ALTO = 62;
    private static final int LISTA_Y = 268;
    private static final int LISTA_ALTO = 48;
    private static final Color MARRON = new Color(86, 50, 20);
    private static final Color MARRON_CLARO = new Color(126, 82, 42);

    private final JLabel titulo;
    private final JLabel etiquetaLista;
    private final JLabel[] resumen;
    private final JLabel[] listaIconos;
    private final JLabel[] listaTextos;
    private final JLabel[] listaPuntos;
    private final JButton volver;
    private final JButton alternar;
    private boolean mostrandoRanking;

    public PantallaEstadisticas(VentanaPrincipal ventana) {
        super(ventana, "estadisticas");
        setFondo("p_estats.png", 0);
        setLayout(null);
        this.titulo = new JLabel("", JLabel.CENTER);
        titulo.setFont(Fuentes.deNegrita(28));
        titulo.setForeground(Estilos.MARRON_OSCURO);
        this.etiquetaLista = new JLabel("", JLabel.CENTER);
        etiquetaLista.setFont(Fuentes.deNegrita(25));
        etiquetaLista.setForeground(Estilos.MARRON_OSCURO);
        this.resumen = new JLabel[FILAS_RESUMEN];
        for (int i = 0; i < resumen.length; i++) {
            resumen[i] = new JLabel();
            resumen[i].setFont(Fuentes.de(18));
            resumen[i].setForeground(MARRON);
        }
        this.listaIconos = new JLabel[FILAS_LISTA];
        this.listaTextos = new JLabel[FILAS_LISTA];
        this.listaPuntos = new JLabel[FILAS_LISTA];
        for (int i = 0; i < FILAS_LISTA; i++) {
            listaIconos[i] = new JLabel();
            listaTextos[i] = new JLabel();
            listaTextos[i].setFont(Fuentes.de(15));
            listaTextos[i].setForeground(MARRON);
            listaPuntos[i] = new JLabel("", JLabel.RIGHT);
            listaPuntos[i].setFont(Fuentes.deNegrita(15));
            listaPuntos[i].setForeground(new Color(160, 88, 18));
        }
        this.volver = Estilos.botonTexto("", Estilos.MARRON_OSCURO, 16);
        this.alternar = Estilos.botonTexto("", Estilos.MARRON_OSCURO, 16);

        add(titulo);
        add(etiquetaLista);
        for (JLabel etiqueta : resumen) {
            add(etiqueta);
        }
        for (int i = 0; i < FILAS_LISTA; i++) {
            add(listaIconos[i]);
            add(listaTextos[i]);
            add(listaPuntos[i]);
        }
        add(volver);
        add(alternar);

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
        alternar.addActionListener(e -> {
            Sonido.efecto("click");
            mostrandoRanking = !mostrandoRanking;
            refrescar();
        });
        mostrandoRanking = false;
    }

    @Override
    public void refrescar() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        titulo.setText(t("Estadísticas", "Statistics"));
        etiquetaLista.setText(mostrandoRanking ? t("Ranking de jugadores", "Player ranking")
                : t("Historial reciente", "Recent history"));
        volver.setText(t("Volver", "Back"));
        alternar.setText(mostrandoRanking ? t("Ver historial", "Show history")
                : t("Ver ranking", "Show ranking"));
        actualizarResumen(actual);
        actualizarLista(actual);
        reposicionar();
    }

    private void actualizarResumen(Usuario actual) {
        int completados = Math.max(0, actual.getNivelesCompletados());
        long tiempoTotal = Math.max(0, actual.getTiempoTotal());
        long promedio = completados == 0 ? 0 : tiempoTotal / completados;
        resumen[0].setText(t("Partidas jugadas: ", "Games played: ") + actual.getPartidasJugadas());
        resumen[1].setText(t("Niveles completados: ", "Levels completed: ") + completados);
        resumen[2].setText(t("Tiempo promedio por nivel: ", "Average time per level: ")
                + formatearTiempo(promedio));
        resumen[3].setText(t("Tiempo total jugado: ", "Total play time: ") + formatearTiempo(tiempoTotal));
        resumen[4].setText(t("Puntaje general: ", "Overall score: ") + actual.getPuntajeGeneral());
        resumen[5].setText(t("Fallos totales: ", "Total mistakes: ") + actual.getFallosTotales());
        Partida partida = ventana.getPartidaActual();
        if (partida == null) {
            resumen[6].setText(t("Ranura actual: sin partida", "Current slot: no game"));
        } else {
            resumen[6].setText(t("Ranura actual: nivel ", "Current slot: level ")
                    + partida.getNivelActual() + "/" + Niveles.total() + " | "
                    + partida.getPorcentajeCompletado() + "%");
        }
    }

    private void actualizarLista(Usuario actual) {
        for (int i = 0; i < FILAS_LISTA; i++) {
            listaIconos[i].setIcon(null);
            listaTextos[i].setText("");
            listaPuntos[i].setText("");
        }
        if (mostrandoRanking) {
            List<Usuario> jugadores = GestorUsuarios.listarOrdenadosPorPuntaje();
            for (int i = 0; i < FILAS_LISTA; i++) {
                if (i < jugadores.size()) {
                    Usuario jugador = jugadores.get(i);
                    listaIconos[i].setIcon(RecursosVisuales.iconoSinFondo(
                            jugador.getAvatarId() + ".png", 28, 28));
                    listaTextos[i].setText(recortar((i + 1) + ". " + jugador.getNombreCompleto()
                            + " (@" + jugador.getNombreUsuario() + ")", 38));
                    listaPuntos[i].setText(jugador.getPuntajeGeneral() + " pts");
                }
            }
            if (jugadores.isEmpty()) {
                listaTextos[0].setText(t("Todavía no hay jugadores registrados",
                        "There are no registered players yet"));
            }
            return;
        }
        List<String> registros = actual.getHistorial();
        if (registros.isEmpty()) {
            listaTextos[0].setText(t("Todavía no hay partidas", "There are no games yet"));
            return;
        }
        for (int i = 0; i < FILAS_LISTA; i++) {
            int indice = registros.size() - 1 - i;
            if (indice >= 0) {
                listaTextos[i].setText(registros.get(indice));
            }
        }
    }

    private String recortar(String texto, int maximo) {
        if (texto == null || texto.length() <= maximo) {
            return texto;
        }
        return texto.substring(0, Math.max(0, maximo - 1)) + "…";
    }

    private String formatearTiempo(long segundos) {
        long total = Math.max(0, segundos);
        long horas = total / 3600;
        long minutos = (total % 3600) / 60;
        long seg = total % 60;
        if (horas > 0) {
            return String.format("%dh %02dm %02ds", horas, minutos, seg);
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

        volver.setFont(Fuentes.deNegrita(tam(16, escala)));
        volver.setBounds(ex(120, escala, offsetX), ey(40, escala, offsetY), tam(215, escala), tam(66, escala));
        alternar.setFont(Fuentes.deNegrita(tam(16, escala)));
        alternar.setBounds(ex(1300, escala, offsetX), ey(40, escala, offsetY), tam(260, escala), tam(66, escala));
        titulo.setFont(Fuentes.deNegrita(tam(28, escala)));
        titulo.setBounds(ex(150, escala, offsetX), ey(158, escala, offsetY), tam(575, escala), tam(82, escala));
        etiquetaLista.setFont(Fuentes.deNegrita(tam(25, escala)));
        etiquetaLista.setBounds(ex(955, escala, offsetX), ey(158, escala, offsetY), tam(575, escala), tam(82, escala));

        for (int i = 0; i < FILAS_RESUMEN; i++) {
            resumen[i].setFont(Fuentes.de(tam(18, escala)));
            resumen[i].setBounds(ex(165, escala, offsetX),
                    ey(RESUMEN_Y + i * RESUMEN_ALTO, escala, offsetY),
                    tam(555, escala), tam(40, escala));
        }
        for (int i = 0; i < FILAS_LISTA; i++) {
            int y = ey(LISTA_Y + i * LISTA_ALTO, escala, offsetY);
            int alto = tam(36, escala);
            int anchoTexto = mostrandoRanking ? 330 : 570;
            listaIconos[i].setBounds(ex(946, escala, offsetX), y, tam(30, escala), tam(30, escala));
            listaTextos[i].setFont(Fuentes.de(tam(15, escala)));
            listaTextos[i].setBounds(ex(982, escala, offsetX), y, tam(anchoTexto, escala), alto);
            listaTextos[i].setForeground(mostrandoRanking ? MARRON_CLARO : MARRON);
            listaPuntos[i].setFont(Fuentes.deNegrita(tam(15, escala)));
            listaPuntos[i].setBounds(ex(1320, escala, offsetX), y, tam(200, escala), alto);
            boolean visible = mostrandoRanking || !listaTextos[i].getText().isEmpty();
            listaPuntos[i].setVisible(mostrandoRanking);
            listaIconos[i].setVisible(mostrandoRanking && listaIconos[i].getIcon() != null);
            listaTextos[i].setVisible(visible);
        }
    }

    private int ex(double imagenX, double escala, double offsetX) {
        return (int) Math.round(offsetX + imagenX * escala);
    }

    private int ey(double imagenY, double escala, double offsetY) {
        return (int) Math.round(offsetY + imagenY * escala);
    }

    private int tam(double imagen, double escala) {
        return Math.max(1, (int) Math.round(imagen * escala));
    }
}
