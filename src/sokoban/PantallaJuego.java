package sokoban;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

public class PantallaJuego extends Pantalla {
    private static final int IMG_ANCHO = 1672;
    private static final int IMG_ALTO = 941;
    private static final Color MARRON = new Color(96, 58, 24);
    private static final Color CREMA = new Color(255, 248, 225);

    private final Usuario usuario;
    private final JuegoSokoban juego;
    private final JLabel titulo;
    private final JLabel mensaje;
    private final JLabel nombreJugador;
    private final JLabel fallosJugador;
    private final JLabel valorPuntaje;
    private final JLabel valorMovimientos;
    private final JLabel valorVidas;
    private final JLabel valorTiempo;
    private final JLabel valorCajas;
    private final JButton volver;
    private final JButton deshacer;
    private final JButton reiniciar;
    private final JButton pausa;
    private final AvatarPanel avatar;
    private final TableroPanel tablero;

    private final PanelPausa panelPausa;
    private final JLabel pausaTitulo;
    private final JLabel pausaAudioTitulo;
    private final JLabel pausaMusicaEtiqueta;
    private final JLabel pausaEfectosEtiqueta;
    private final JButton pausaReanudar;
    private final JButton pausaReiniciar;
    private final JButton pausaSalir;
    private final JButton pausaProbar;
    private final JSlider pausaMusica;
    private final JSlider pausaEfectos;
    private final CheckDibujado pausaMusicaActiva;
    private final CheckDibujado pausaSilencio;

    private ImageIcon fondoNivel;
    private EstadoJuego estado;
    private String direccion = "down";
    private boolean victoriaProcesada;
    private boolean finProcesado;
    private boolean resultadoMostrado;
    private int ultimoNivel;
    private int ultimosMovimientos;
    private int ultimosEmpujes;
    private int ultimasVidas;
    private boolean sincronizandoAudio;

    public PantallaJuego(VentanaPrincipal ventana, Usuario usuario, int nivel) {
        this(ventana, usuario, 1, nivel, true);
    }

    public PantallaJuego(VentanaPrincipal ventana, Usuario usuario, int ranura, int nivel) {
        this(ventana, usuario, ranura, nivel, true);
    }

    public PantallaJuego(VentanaPrincipal ventana, Usuario usuario, int ranura, int nivel, boolean reanudar) {
        super(ventana, "juego");
        this.usuario = usuario;
        this.juego = new JuegoSokoban(GestorUsuarios.carpetaPartida(usuario.getNombreUsuario()),
                ranura, nivel, reanudar);
        setLayout(null);

        this.titulo = new JLabel("", SwingConstants.CENTER);
        this.titulo.setForeground(new Color(80, 46, 18));
        this.mensaje = new JLabel(" ", SwingConstants.CENTER);
        this.mensaje.setForeground(new Color(70, 44, 16));
        this.nombreJugador = new JLabel("", SwingConstants.RIGHT);
        this.nombreJugador.setForeground(CREMA);
        this.fallosJugador = new JLabel("", SwingConstants.RIGHT);
        this.fallosJugador.setForeground(CREMA);
        this.valorPuntaje = crearValor();
        this.valorMovimientos = crearValor();
        this.valorVidas = crearValor();
        this.valorTiempo = crearValor();
        this.valorCajas = crearValor();
        this.volver = Estilos.botonTexto("", new Color(80, 46, 18), 16);
        this.deshacer = Estilos.boton("");
        this.reiniciar = Estilos.boton("");
        this.pausa = Estilos.boton("");
        this.avatar = new AvatarPanel(usuario.getAvatarId(), 82);
        this.tablero = new TableroPanel();

        add(tablero);
        add(titulo);
        add(mensaje);
        add(nombreJugador);
        add(fallosJugador);
        add(valorPuntaje);
        add(valorMovimientos);
        add(valorVidas);
        add(valorTiempo);
        add(valorCajas);
        add(avatar);
        add(volver);
        add(deshacer);
        add(reiniciar);
        add(pausa);

        this.panelPausa = new PanelPausa();
        this.pausaTitulo = new JLabel("", SwingConstants.CENTER);
        this.pausaTitulo.setForeground(CREMA);
        this.pausaAudioTitulo = new JLabel("", SwingConstants.CENTER);
        this.pausaAudioTitulo.setForeground(new Color(255, 226, 170));
        this.pausaMusicaEtiqueta = new JLabel("", SwingConstants.LEFT);
        this.pausaMusicaEtiqueta.setForeground(CREMA);
        this.pausaEfectosEtiqueta = new JLabel("", SwingConstants.LEFT);
        this.pausaEfectosEtiqueta.setForeground(CREMA);
        this.pausaReanudar = Estilos.botonTexto("", CREMA, 22);
        this.pausaReiniciar = Estilos.botonTexto("", CREMA, 20);
        this.pausaSalir = Estilos.botonTexto("", CREMA, 20);
        this.pausaProbar = Estilos.botonTexto("", new Color(255, 208, 110), 16);
        this.pausaMusica = new JSlider(0, 100, 70);
        this.pausaEfectos = new JSlider(0, 100, 80);
        for (JSlider slider : new JSlider[]{pausaMusica, pausaEfectos}) {
            slider.setOpaque(false);
            slider.setUI(new SliderSimple(slider));
        }
        this.pausaMusicaActiva = new CheckDibujado(CREMA);
        this.pausaSilencio = new CheckDibujado(CREMA);

        panelPausa.add(pausaTitulo);
        panelPausa.add(pausaReanudar);
        panelPausa.add(pausaReiniciar);
        panelPausa.add(pausaAudioTitulo);
        panelPausa.add(pausaMusicaEtiqueta);
        panelPausa.add(pausaMusica);
        panelPausa.add(pausaMusicaActiva);
        panelPausa.add(pausaEfectosEtiqueta);
        panelPausa.add(pausaEfectos);
        panelPausa.add(pausaSilencio);
        panelPausa.add(pausaProbar);
        panelPausa.add(pausaSalir);
        panelPausa.setVisible(false);
        add(panelPausa);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reposicionar();
            }
        });

        valorTiempo.setToolTipText(t("Doble clic: 10 segundos", "Double click: 10 seconds"));
        valorTiempo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Sonido.efecto("click");
                    juego.forzarTiempo(10);
                }
            }
        });

        volver.setToolTipText(t("Volver al mapa", "Back to map"));
        volver.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.volverAlMapa();
        });
        deshacer.addActionListener(e -> {
            Sonido.efecto("deshacer");
            juego.deshacer();
        });
        reiniciar.addActionListener(e -> {
            Sonido.efecto("reiniciar");
            juego.reiniciar();
        });
        pausa.addActionListener(e -> {
            Sonido.efecto("pausa");
            juego.alternarPausa();
        });

        pausaReanudar.addActionListener(e -> {
            Sonido.efecto("click");
            juego.alternarPausa();
        });
        pausaReiniciar.addActionListener(e -> {
            Sonido.efecto("reiniciar");
            juego.reiniciar();
            juego.alternarPausa();
        });
        pausaSalir.addActionListener(e -> {
            Sonido.efecto("click");
            juego.guardarAhora();
            ventana.volverAlMapa();
        });
        pausaProbar.addActionListener(e -> {
            Sonido.efecto("click");
            Sonido.vistaPrevia(Sonido.getPistaMenu());
        });
        pausaMusica.addChangeListener(e -> {
            if (sincronizandoAudio) {
                return;
            }
            Sonido.setVolumenMusica(pausaMusica.getValue() / 100.0);
        });
        pausaEfectos.addChangeListener(e -> {
            if (sincronizandoAudio) {
                return;
            }
            Sonido.setVolumenEfectos(pausaEfectos.getValue() / 100.0);
        });
        MouseAdapter persistir = new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                persistirAudio();
            }
        };
        pausaMusica.addMouseListener(persistir);
        pausaEfectos.addMouseListener(persistir);
        pausaMusicaActiva.addActionListener(e -> {
            Sonido.setMusicaActiva(pausaMusicaActiva.isSelected());
            persistirAudio();
        });
        pausaSilencio.addActionListener(e -> {
            Sonido.setSilenciado(pausaSilencio.isSelected());
            pausaEfectos.setEnabled(!pausaSilencio.isSelected());
            pausaMusica.setEnabled(!pausaSilencio.isSelected() && pausaMusicaActiva.isSelected());
            persistirAudio();
        });

        instalarTeclas();
        juego.addListener(this::actualizar);
        estado = juego.getEstado();
        ultimosMovimientos = estado.getMovimientos();
        ultimosEmpujes = estado.getEmpujes();
        ultimasVidas = estado.getVidas();
        ultimoNivel = estado.getNumeroNivel();
        cargarFondo();
        Sonido.reproducirNivel(ultimoNivel);
        actualizar();
        juego.iniciar();
    }

    private JLabel crearValor() {
        JLabel etiqueta = new JLabel("", SwingConstants.CENTER);
        etiqueta.setForeground(MARRON);
        return etiqueta;
    }

    @Override
    public void refrescar() {
        actualizar();
    }

    @Override
    public void liberar() {
        juego.detener();
    }

    private void instalarTeclas() {
        InputMap entrada = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = getActionMap();
        enlazar(entrada, acciones, "arriba", KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), () -> mover(0, -1, "up"));
        enlazar(entrada, acciones, "abajo", KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), () -> mover(0, 1, "down"));
        enlazar(entrada, acciones, "izquierda", KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), () -> mover(-1, 0, "left"));
        enlazar(entrada, acciones, "derecha", KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), () -> mover(1, 0, "right"));
        enlazar(entrada, acciones, "w", KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), () -> mover(0, -1, "up"));
        enlazar(entrada, acciones, "s", KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), () -> mover(0, 1, "down"));
        enlazar(entrada, acciones, "a", KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), () -> mover(-1, 0, "left"));
        enlazar(entrada, acciones, "d", KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), () -> mover(1, 0, "right"));
        enlazar(entrada, acciones, "z", KeyStroke.getKeyStroke(KeyEvent.VK_Z, 0), () -> {
            Sonido.efecto("deshacer");
            juego.deshacer();
        });
        enlazar(entrada, acciones, "r", KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), () -> {
            Sonido.efecto("reiniciar");
            juego.reiniciar();
        });
        enlazar(entrada, acciones, "p", KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), () -> {
            Sonido.efecto("pausa");
            juego.alternarPausa();
        });
        enlazar(entrada, acciones, "escape", KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), () -> {
            Sonido.efecto("pausa");
            juego.alternarPausa();
        });
    }

    private void enlazar(InputMap entrada, ActionMap acciones, String nombre, KeyStroke tecla, Runnable accion) {
        entrada.put(tecla, nombre);
        acciones.put(nombre, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }

    private void mover(int dx, int dy, String nuevaDireccion) {
        direccion = nuevaDireccion;
        juego.mover(dx, dy);
        tablero.repaint();
    }

    private void actualizar() {
        estado = juego.getEstado();
        if (resultadoMostrado) {
            return;
        }
        int movimientosAhora = estado.getMovimientos();
        int empujesAhora = estado.getEmpujes();
        int vidasAhora = estado.getVidas();
        boolean ganoAhora = estado.isVictoriaNivel() && !victoriaProcesada;
        boolean perdioAhora = estado.isJuegoTerminado() && !estado.isVictoriaNivel()
                && !victoriaProcesada && !finProcesado;
        if (vidasAhora < ultimasVidas) {
            Sonido.efecto("vida");
        } else if (movimientosAhora == ultimosMovimientos + 1) {
            Sonido.efecto(empujesAhora == ultimosEmpujes + 1 ? "empujar" : "mover");
        }
        ultimosMovimientos = movimientosAhora;
        ultimosEmpujes = empujesAhora;
        ultimasVidas = vidasAhora;
        if (ganoAhora) {
            Sonido.efecto("victoria");
        }
        if (perdioAhora) {
            Sonido.efecto("derrota");
        }
        if (estado.getNumeroNivel() != ultimoNivel) {
            ultimoNivel = estado.getNumeroNivel();
            Sonido.reproducirNivel(ultimoNivel);
        }
        cargarFondo();
        if (estado.isVictoriaNivel()) {
            if (!victoriaProcesada) {
                victoriaProcesada = true;
                usuario.registrarNivelCompletado(estado.getNumeroNivel(), estado.getPuntajeNivel(),
                        estado.getTiempoNivel(), estado.getFallosNivel());
                ventana.guardarUsuario();
                mostrarResultado(true);
                return;
            }
        } else {
            victoriaProcesada = false;
            if (estado.isJuegoTerminado() && !finProcesado) {
                finProcesado = true;
                usuario.registrarPartidaFallida(estado.getNumeroNivel(), estado.getTiempoNivel(),
                        estado.getFallosNivel());
                ventana.guardarUsuario();
                mostrarResultado(false);
                return;
            }
        }
        String limite = estado.getLimiteMovimientos() > 0 ? "/" + estado.getLimiteMovimientos() : "";
        titulo.setText(t("Nivel ", "Level ") + estado.getNumeroNivel() + "/" + Niveles.total()
                + " - " + estado.getNombreNivel(ventana.isIngles()));
        mensaje.setText(estado.getMensaje() == null ? " " : estado.getMensaje().getTexto(ventana.isIngles()));
        nombreJugador.setText("@" + usuario.getNombreUsuario());
        fallosJugador.setText(t("Fallos ", "Mistakes ") + estado.getFallos());
        valorPuntaje.setText(String.valueOf(estado.getPuntaje()));
        valorMovimientos.setText(estado.getMovimientos() + limite);
        valorVidas.setText(String.valueOf(estado.getVidas()));
        valorTiempo.setText(Math.max(0, estado.getTiempoRestante()) + "s");
        valorCajas.setText(estado.getCajasEnObjetivo() + "/" + estado.getTotalCajas());
        deshacer.setText(t("Deshacer", "Undo"));
        reiniciar.setText(t("Reiniciar", "Restart"));
        pausa.setText(estado.isPausado() ? t("Reanudar", "Resume") : t("Pausa", "Pause"));
        pausa.setEnabled(!estado.isJuegoTerminado() && !estado.isVictoriaNivel());
        avatar.setAvatarId(usuario.getAvatarId());
        boolean mostrarPausa = estado.isPausado() && !estado.isVictoriaNivel() && !estado.isJuegoTerminado();
        panelPausa.setVisible(mostrarPausa);
        if (mostrarPausa) {
            actualizarControlesPausa();
        }
        reposicionar();
        tablero.repaint();
    }

    private void mostrarResultado(boolean victoria) {
        if (resultadoMostrado) {
            return;
        }
        resultadoMostrado = true;
        panelPausa.setVisible(false);
        int estrellas = victoria ? juego.getEstrellasNivel(estado.getNumeroNivel()) : 0;
        ResultadoNivel resultado = new ResultadoNivel(victoria, estado.getNumeroNivel(),
                estado.getNombreNivel(ventana.isIngles()), estado.getMovimientos(), estado.getPuntajeNivel(),
                estado.getPuntaje(), estado.getFallosNivel(), estado.getTiempoNivel(),
                estado.getTiempoRestante(), estado.getCajasEnObjetivo(), estado.getTotalCajas(), estrellas);
        ventana.mostrarResultado(resultado);
    }

    private void actualizarControlesPausa() {
        sincronizandoAudio = true;
        try {
            pausaTitulo.setText(t("Pausa", "Paused"));
            pausaAudioTitulo.setText(t("Audio", "Audio"));
            pausaMusicaEtiqueta.setText(t("Volumen de música", "Music volume"));
            pausaEfectosEtiqueta.setText(t("Volumen de efectos", "Effects volume"));
            pausaReanudar.setText(t("Reanudar partida", "Resume game"));
            pausaReiniciar.setText(t("Reiniciar nivel", "Restart level"));
            pausaSalir.setText(t("Guardar y salir al mapa", "Save and exit to map"));
            pausaProbar.setText(t("Probar pista", "Preview track"));
            pausaMusica.setValue((int) Math.round(Sonido.getVolumenMusica() * 100));
            pausaEfectos.setValue((int) Math.round(Sonido.getVolumenEfectos() * 100));
            pausaMusicaActiva.setSelected(Sonido.isMusicaActiva());
            pausaSilencio.setSelected(Sonido.isSilenciado());
            pausaMusicaActiva.setToolTipText(t("Música activa", "Music on"));
            pausaSilencio.setToolTipText(t("Silenciar todo", "Mute all"));
            pausaMusica.setEnabled(!Sonido.isSilenciado() && Sonido.isMusicaActiva());
            pausaEfectos.setEnabled(!Sonido.isSilenciado());
        } finally {
            sincronizandoAudio = false;
        }
    }

    private void persistirAudio() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        actual.setMusicaActiva(pausaMusicaActiva.isSelected());
        actual.setSilenciado(pausaSilencio.isSelected());
        actual.setVolumenMusica(pausaMusica.getValue() / 100.0);
        actual.setVolumenEfectos(pausaEfectos.getValue() / 100.0);
        ventana.guardarUsuario();
    }

    private void cargarFondo() {
        if (estado == null) {
            return;
        }
        char[][] celdas = estado.getCeldas();
        if (celdas.length == 0) {
            return;
        }
        int filas = celdas.length;
        int columnas = 0;
        for (char[] fila : celdas) {
            columnas = Math.max(columnas, fila.length);
        }
        ImageIcon icono = RecursosVisuales.icono(imagenNivel(filas, columnas));
        if (icono != null && icono != fondoNivel) {
            fondoNivel = icono;
            repaint();
        }
    }

    private static String imagenNivel(int filas, int columnas) {
        if (filas == 9 && columnas == 9) {
            return "nivel_9x9.png";
        }
        if (filas == 7 && columnas == 8) {
            return "nivel_8x7.png";
        }
        if (filas == 7 && columnas == 7) {
            return "nivel_7x7.png";
        }
        return "nivel_6x5.png";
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

        titulo.setFont(Fuentes.deNegrita(tamano(30, escala)));
        mensaje.setFont(Fuentes.de(tamano(19, escala)));
        nombreJugador.setFont(Fuentes.deNegrita(tamano(24, escala)));
        fallosJugador.setFont(Fuentes.de(tamano(20, escala)));
        valorPuntaje.setFont(Fuentes.deNegrita(tamano(30, escala)));
        valorMovimientos.setFont(Fuentes.deNegrita(tamano(30, escala)));
        valorVidas.setFont(Fuentes.deNegrita(tamano(30, escala)));
        valorTiempo.setFont(Fuentes.deNegrita(tamano(30, escala)));
        valorCajas.setFont(Fuentes.deNegrita(tamano(30, escala)));
        volver.setFont(Fuentes.deNegrita(tamano(16, escala)));
        deshacer.setFont(Fuentes.deNegrita(tamano(20, escala)));
        reiniciar.setFont(Fuentes.deNegrita(tamano(20, escala)));
        pausa.setFont(Fuentes.deNegrita(tamano(20, escala)));

        volver.setBounds(ex(48, escala, offsetX), ey(28, escala, offsetY), tam(185, escala), tam(158, escala));
        titulo.setBounds(ex(500, escala, offsetX), ey(55, escala, offsetY), tam(640, escala), tam(78, escala));
        mensaje.setBounds(ex(500, escala, offsetX), ey(172, escala, offsetY), tam(640, escala), tam(36, escala));
        avatar.setBounds(ex(1244, escala, offsetX), ey(2, escala, offsetY), tam(88, escala), tam(88, escala));
        nombreJugador.setBounds(ex(1330, escala, offsetX), ey(4, escala, offsetY), tam(310, escala), tam(44, escala));
        fallosJugador.setBounds(ex(1330, escala, offsetX), ey(52, escala, offsetY), tam(310, escala), tam(38, escala));
        valorPuntaje.setBounds(ex(1502, escala, offsetX), ey(342, escala, offsetY), tam(116, escala), tam(46, escala));
        valorMovimientos.setBounds(ex(1502, escala, offsetX), ey(433, escala, offsetY), tam(116, escala), tam(46, escala));
        valorVidas.setBounds(ex(1502, escala, offsetX), ey(524, escala, offsetY), tam(116, escala), tam(46, escala));
        valorTiempo.setBounds(ex(1502, escala, offsetX), ey(615, escala, offsetY), tam(116, escala), tam(46, escala));
        valorCajas.setBounds(ex(1502, escala, offsetX), ey(708, escala, offsetY), tam(116, escala), tam(46, escala));
        deshacer.setBounds(ex(401, escala, offsetX), ey(876, escala, offsetY), tam(200, escala), tam(56, escala));
        reiniciar.setBounds(ex(625, escala, offsetX), ey(876, escala, offsetY), tam(200, escala), tam(56, escala));
        pausa.setBounds(ex(849, escala, offsetX), ey(876, escala, offsetY), tam(150, escala), tam(56, escala));
        tablero.setBounds(0, 0, getWidth(), getHeight());

        int px = ex(466, escala, offsetX);
        int py = ey(172, escala, offsetY);
        int pw = tam(740, escala);
        int ph = tam(600, escala);
        panelPausa.setBounds(px, py, pw, ph);
        reposicionarPausa();
    }

    private void reposicionarPausa() {
        int pw = panelPausa.getWidth();
        int ph = panelPausa.getHeight();
        if (pw <= 0 || ph <= 0) {
            return;
        }
        int margen = (int) Math.round(pw * 0.07);
        int ancho = pw - margen * 2;
        int altoBoton = (int) Math.round(ph * 0.085);
        int y = (int) Math.round(ph * 0.05);
        pausaTitulo.setFont(Fuentes.deNegrita(Math.max(14, (int) Math.round(ph * 0.06))));
        pausaTitulo.setBounds(margen, y, ancho, (int) Math.round(ph * 0.09));
        y += (int) Math.round(ph * 0.10);
        pausaReanudar.setFont(Fuentes.deNegrita(Math.max(12, (int) Math.round(ph * 0.038))));
        pausaReanudar.setBounds(margen, y, ancho, altoBoton);
        y += altoBoton + (int) Math.round(ph * 0.02);
        pausaReiniciar.setFont(Fuentes.deNegrita(Math.max(11, (int) Math.round(ph * 0.034))));
        pausaReiniciar.setBounds(margen, y, ancho, altoBoton);
        y += altoBoton + (int) Math.round(ph * 0.025);
        pausaAudioTitulo.setFont(Fuentes.deNegrita(Math.max(12, (int) Math.round(ph * 0.038))));
        pausaAudioTitulo.setBounds(margen, y, ancho, (int) Math.round(ph * 0.06));
        y += (int) Math.round(ph * 0.065);
        int etiquetaAncho = (int) Math.round(pw * 0.30);
        int sliderAncho = (int) Math.round(pw * 0.48);
        int checkAncho = (int) Math.round(pw * 0.10);
        pausaMusicaEtiqueta.setFont(Fuentes.de(Math.max(10, (int) Math.round(ph * 0.028))));
        pausaMusicaEtiqueta.setBounds(margen, y, etiquetaAncho, (int) Math.round(ph * 0.05));
        pausaMusica.setBounds(margen + etiquetaAncho, y, sliderAncho, (int) Math.round(ph * 0.05));
        pausaMusicaActiva.setBounds(margen + etiquetaAncho + sliderAncho + (int) Math.round(pw * 0.02), y,
                checkAncho, (int) Math.round(ph * 0.05));
        y += (int) Math.round(ph * 0.07);
        pausaEfectosEtiqueta.setFont(Fuentes.de(Math.max(10, (int) Math.round(ph * 0.028))));
        pausaEfectosEtiqueta.setBounds(margen, y, etiquetaAncho, (int) Math.round(ph * 0.05));
        pausaEfectos.setBounds(margen + etiquetaAncho, y, sliderAncho, (int) Math.round(ph * 0.05));
        pausaSilencio.setBounds(margen + etiquetaAncho + sliderAncho + (int) Math.round(pw * 0.02), y,
                checkAncho, (int) Math.round(ph * 0.05));
        y += (int) Math.round(ph * 0.075);
        pausaProbar.setFont(Fuentes.deNegrita(Math.max(10, (int) Math.round(ph * 0.03))));
        pausaProbar.setBounds(margen + etiquetaAncho, y, sliderAncho, (int) Math.round(ph * 0.05));
        y += (int) Math.round(ph * 0.065);
        pausaSalir.setFont(Fuentes.deNegrita(Math.max(11, (int) Math.round(ph * 0.034))));
        pausaSalir.setBounds(margen, y, ancho, altoBoton);
    }

    private int tamano(int valor, double escala) {
        return Math.max(10, (int) Math.round(valor * escala));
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
        if (fondoNivel == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RecursosVisuales.pintarFondo(g2, fondoNivel.getImage(), getWidth(), getHeight());
        g2.dispose();
    }

    private class PanelPausa extends JPanel {
        PanelPausa() {
            super(null);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            int radio = Math.max(16, (int) Math.round(h * 0.05));
            g2.setColor(new Color(16, 12, 20, 225));
            g2.fillRoundRect(0, 0, w - 1, h - 1, radio, radio);
            g2.setColor(new Color(245, 196, 92, 235));
            g2.setStroke(new BasicStroke(Math.max(2f, h / 220f)));
            g2.drawRoundRect(1, 1, w - 3, h - 3, radio, radio);
            g2.setColor(new Color(255, 246, 218, 115));
            g2.setStroke(new BasicStroke(Math.max(1f, h / 300f)));
            for (JSlider slider : new JSlider[]{pausaMusica, pausaEfectos}) {
                if (!slider.isVisible() || slider.getWidth() <= 0) {
                    continue;
                }
                int y = slider.getY() + slider.getHeight() / 2;
                g2.drawLine(slider.getX() + 6, y, slider.getX() + slider.getWidth() - 6, y);
            }
            g2.dispose();
        }
    }

    private class TableroPanel extends JPanel {
        private static final double BOARD_X = 240.0;
        private static final double BOARD_Y = 224.0;
        private static final double BOARD_W = 930.0;
        private static final double BOARD_H = 640.0;

        TableroPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (estado == null || estado.getCeldas().length == 0) {
                return;
            }
            int anchoPanel = getWidth();
            int altoPanel = getHeight();
            if (anchoPanel <= 0 || altoPanel <= 0) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            char[][] celdas = estado.getCeldas();
            int filas = celdas.length;
            int columnas = 0;
            for (char[] fila : celdas) {
                columnas = Math.max(columnas, fila.length);
            }
            if (filas == 0 || columnas == 0) {
                g2.dispose();
                return;
            }

            double escala = Math.min((double) anchoPanel / IMG_ANCHO, (double) altoPanel / IMG_ALTO);
            double dibujoAncho = IMG_ANCHO * escala;
            double dibujoAlto = IMG_ALTO * escala;
            double offsetX = (anchoPanel - dibujoAncho) / 2.0;
            double offsetY = (altoPanel - dibujoAlto) / 2.0;
            int tableroX = (int) Math.round(offsetX + BOARD_X * escala);
            int tableroY = (int) Math.round(offsetY + BOARD_Y * escala);
            int tableroAncho = (int) Math.round(BOARD_W * escala);
            int tableroAlto = (int) Math.round(BOARD_H * escala);
            double celdaAncho = (double) tableroAncho / columnas;
            double celdaAlto = (double) tableroAlto / filas;
            int cw = Math.max(1, (int) Math.ceil(celdaAncho));
            int ch = Math.max(1, (int) Math.ceil(celdaAlto));

            ImageIcon muro = RecursosVisuales.iconoEscalado("muro.png", cw + 1, ch + 1);
            for (int y = 0; y < filas; y++) {
                for (int x = 0; x < celdas[y].length; x++) {
                    if (celdas[y][x] != '#') {
                        continue;
                    }
                    int px = (int) Math.round(tableroX + x * celdaAncho);
                    int py = (int) Math.round(tableroY + y * celdaAlto);
                    if (muro != null) {
                        g2.drawImage(muro.getImage(), px, py, null);
                    } else {
                        g2.setColor(new Color(48, 70, 40, 235));
                        g2.fillRoundRect(px + 2, py + 2, cw - 4, ch - 4, 10, 10);
                    }
                }
            }
            for (int y = 0; y < filas; y++) {
                for (int x = 0; x < celdas[y].length; x++) {
                    if (celdas[y][x] != '.') {
                        continue;
                    }
                    int px = (int) Math.round(tableroX + x * celdaAncho);
                    int py = (int) Math.round(tableroY + y * celdaAlto);
                    dibujarMeta(g2, px, py, cw, ch);
                }
            }

            ImageIcon caja = RecursosVisuales.iconoSinFondo("cajita.png", cw, ch);
            for (Entidad entidad : estado.getEntidades()) {
                int x = entidad.getX();
                int y = entidad.getY();
                if (x < 0 || y < 0 || y >= filas || x >= celdas[y].length) {
                    continue;
                }
                int px = (int) Math.round(tableroX + x * celdaAncho);
                int py = (int) Math.round(tableroY + y * celdaAlto);
                if (entidad instanceof Caja) {
                    boolean enObjetivo = celdas[y][x] == '.';
                    if (enObjetivo) {
                        g2.setColor(new Color(255, 214, 90, 90));
                        g2.fillOval(px, py + ch / 5, cw, ch);
                    }
                    if (caja != null) {
                        g2.drawImage(caja.getImage(), px, py, null);
                    } else {
                        g2.setColor(enObjetivo ? new Color(70, 180, 110) : entidad.getColor());
                        g2.fillRoundRect(px + 4, py + 4, cw - 8, ch - 8, 6, 6);
                    }
                } else if (entidad instanceof Jugador) {
                    dibujarJugador(g2, px, py, cw, ch);
                }
            }

            if (estado.isPausado() && !victoriaProcesada && !estado.isJuegoTerminado() && !panelPausa.isVisible()) {
                g2.setColor(new Color(0, 0, 0, 135));
                g2.fillRoundRect(tableroX - 12, tableroY - 12, tableroAncho + 24, tableroAlto + 24, 24, 24);
                g2.setColor(Color.WHITE);
                g2.setFont(Fuentes.deNegrita(Math.max(20, Math.min(34, tableroAncho / 18))));
                String texto = t("PAUSA", "PAUSED");
                int anchoTexto = g2.getFontMetrics().stringWidth(texto);
                g2.drawString(texto, anchoPanel / 2 - anchoTexto / 2, altoPanel / 2);
            }
            g2.dispose();
        }

        private void dibujarMeta(Graphics2D g2, int px, int py, int cw, int ch) {
            double centroX = px + cw / 2.0;
            double centroY = py + ch / 2.0;
            double radio = Math.min(cw, ch) * 0.30;
            int brillo = (int) Math.round(radio * 3.0);
            g2.setColor(new Color(255, 214, 110, 55));
            g2.fillOval((int) Math.round(centroX) - brillo / 2, (int) Math.round(centroY) - brillo / 2,
                    brillo, brillo);
            int[] xs = new int[10];
            int[] ys = new int[10];
            for (int i = 0; i < 10; i++) {
                double angulo = -Math.PI / 2 + i * Math.PI / 5;
                double distancia = (i % 2 == 0) ? radio : radio * 0.45;
                xs[i] = (int) Math.round(centroX + Math.cos(angulo) * distancia);
                ys[i] = (int) Math.round(centroY + Math.sin(angulo) * distancia);
            }
            g2.setPaint(new GradientPaint((float) (centroX - radio), (float) (centroY - radio),
                    new Color(255, 240, 160), (float) (centroX + radio), (float) (centroY + radio),
                    new Color(228, 148, 24)));
            g2.fillPolygon(xs, ys, 10);
            g2.setColor(new Color(122, 72, 12));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawPolygon(xs, ys, 10);
        }

        private void dibujarJugador(Graphics2D g2, int px, int py, int cw, int ch) {
            boolean empuja = empujaCaja();
            String archivo;
            boolean voltear = false;
            if (estado.isVictoriaNivel()) {
                archivo = "m_cam_d.png";
            } else if (estado.isJuegoTerminado()) {
                archivo = "m_cam_w.png";
            } else if (empuja) {
                switch (direccion) {
                    case "up":
                        archivo = "m_emp_w.png";
                        break;
                    case "down":
                        archivo = "m_emp_d.png";
                        break;
                    case "left":
                        archivo = "m_emp_a.png";
                        break;
                    default:
                        archivo = "m_emp_s.png";
                        break;
                }
            } else {
                switch (direccion) {
                    case "up":
                        archivo = "m_cam_w.png";
                        break;
                    case "down":
                        archivo = "m_emp_d.png";
                        break;
                    case "left":
                        archivo = "m_cam_d.png";
                        voltear = true;
                        break;
                    default:
                        archivo = "m_cam_d.png";
                        break;
                }
            }
            ImageIcon icono = RecursosVisuales.iconoSinFondo(archivo, cw, ch);
            if (icono == null) {
                g2.setColor(new Color(150, 100, 60));
                g2.fillOval(px + 6, py + 6, cw - 12, ch - 12);
                return;
            }
            if (voltear) {
                g2.drawImage(icono.getImage(), px + cw, py, -cw, ch, this);
            } else {
                g2.drawImage(icono.getImage(), px, py, cw, ch, this);
            }
        }

        private boolean empujaCaja() {
            Jugador jugador = null;
            for (Entidad entidad : estado.getEntidades()) {
                if (entidad instanceof Jugador) {
                    jugador = (Jugador) entidad;
                    break;
                }
            }
            if (jugador == null) {
                return false;
            }
            int dx = 0;
            int dy = 0;
            if ("up".equals(direccion)) {
                dy = -1;
            } else if ("down".equals(direccion)) {
                dy = 1;
            } else if ("left".equals(direccion)) {
                dx = -1;
            } else if ("right".equals(direccion)) {
                dx = 1;
            }
            for (Entidad entidad : estado.getEntidades()) {
                if (entidad instanceof Caja && entidad.getX() == jugador.getX() + dx
                        && entidad.getY() == jugador.getY() + dy) {
                    return true;
                }
            }
            return false;
        }
    }
}
