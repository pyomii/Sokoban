package sokoban;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Pantalla de configuracion construida sobre bg_config2.png.
 *
 * Reune en una sola vista los datos personales, la galeria de avatares, el
 * selector de idioma, el listado de pistas, los volumenes independientes, el
 * silencio, la musica activa y la eliminacion de la cuenta con doble
 * confirmacion. Todos los cambios de audio e idioma se aplican al instante.
 */
public class PantallaConfiguracion extends Pantalla {
    private static final int IMG_ANCHO = 1672;
    private static final int IMG_ALTO = 941;

    private static final Color MARRON = new Color(86, 50, 20);
    private static final Color MARRON_CLARO = new Color(126, 82, 42);
    private static final Color CREMA = new Color(255, 248, 226);
    private static final Color CAMPO = new Color(74, 44, 18);
    private static final Color EXITO = new Color(32, 120, 60);
    private static final Color ERROR = new Color(158, 42, 30);

    private static final double[] AVATAR_X = {692, 931, 1170, 1410};
    private static final double[] AVATAR_Y = {258, 422};

    private final JLabel titulo;
    private final JLabel etiquetaVistaPrevia;
    private final JLabel etiquetaAvatares;
    private final JLabel etiquetaDatos;
    private final JLabel etiquetaAudio;
    private final JLabel etiquetaUsuario;
    private final JLabel etiquetaRegistro;
    private final JLabel etiquetaUltima;
    private final JLabel etiquetaNombre;
    private final JLabel etiquetaClaveActual;
    private final JLabel etiquetaClaveNueva;
    private final JLabel etiquetaClaveConfirmar;
    private final JLabel etiquetaIdioma;
    private final JLabel etiquetaPista;
    private final JLabel etiquetaMusica;
    private final JLabel etiquetaEfectos;
    private final JLabel textoMusicaActiva;
    private final JLabel textoSilencio;
    private final JLabel valorMusica;
    private final JLabel valorEfectos;
    private final JLabel mensaje;
    private final JLabel borrarCuenta;
    private final JLabel cancelarEliminar;

    private final JTextField campoNombre;
    private final JPasswordField campoActual;
    private final JPasswordField campoNueva;
    private final JPasswordField campoConfirmar;

    private final JButton volver;
    private final JButton guardar;
    private final JButton selectorIdioma;
    private final JButton selectorPista;
    private final JButton probarPista;
    private final JButton[] botonesAvatar;
    private final AvatarPanel vistaPrevia;

    private final JSlider musica;
    private final JSlider efectos;
    private final CheckDibujado checkMusica;
    private final CheckDibujado checkSilencio;

    private String avatarSeleccionado = "av1";
    private boolean inglesSeleccionado;
    private int pistaSeleccionada;
    private boolean confirmandoBorrado;
    private boolean sincronizando;

    public PantallaConfiguracion(VentanaPrincipal ventana) {
        super(ventana, "configuracion");
        setFondo("bg_config2.png", 0);
        setLayout(null);

        this.titulo = new JLabel("", SwingConstants.CENTER);
        titulo.setFont(Fuentes.deNegrita(34));
        titulo.setForeground(MARRON);
        this.etiquetaVistaPrevia = new JLabel("", SwingConstants.CENTER);
        this.etiquetaAvatares = new JLabel("", SwingConstants.CENTER);
        this.etiquetaDatos = new JLabel("", SwingConstants.LEFT);
        this.etiquetaAudio = new JLabel("", SwingConstants.LEFT);
        for (JLabel etiqueta : new JLabel[]{etiquetaVistaPrevia, etiquetaAvatares,
                etiquetaDatos, etiquetaAudio}) {
            etiqueta.setFont(Fuentes.deNegrita(22));
            etiqueta.setForeground(new Color(110, 62, 20));
        }
        this.etiquetaUsuario = crearEtiquetaInfo();
        this.etiquetaRegistro = crearEtiquetaInfo();
        this.etiquetaUltima = crearEtiquetaInfo();
        this.etiquetaNombre = crearEtiquetaCampo();
        this.etiquetaClaveActual = crearEtiquetaCampo();
        this.etiquetaClaveNueva = crearEtiquetaCampo();
        this.etiquetaClaveConfirmar = crearEtiquetaCampo();
        this.etiquetaIdioma = crearEtiquetaCampo();
        this.etiquetaPista = crearEtiquetaCampo();
        this.etiquetaMusica = crearEtiquetaCampo();
        this.etiquetaEfectos = crearEtiquetaCampo();
        this.textoMusicaActiva = crearEtiquetaCampo();
        this.textoSilencio = crearEtiquetaCampo();
        this.valorMusica = new JLabel("", SwingConstants.RIGHT);
        this.valorEfectos = new JLabel("", SwingConstants.RIGHT);
        for (JLabel valor : new JLabel[]{valorMusica, valorEfectos}) {
            valor.setFont(Fuentes.deNegrita(15));
            valor.setForeground(MARRON);
        }

        this.campoNombre = new JTextField();
        this.campoActual = new JPasswordField();
        this.campoNueva = new JPasswordField();
        this.campoConfirmar = new JPasswordField();
        for (JTextField campo : new JTextField[]{campoNombre, campoActual, campoNueva, campoConfirmar}) {
            Estilos.estiloCampo(campo, 17, CAMPO);
        }

        this.mensaje = new JLabel("", SwingConstants.CENTER);
        mensaje.setFont(Fuentes.de(15));
        mensaje.setForeground(MARRON);
        this.borrarCuenta = new JLabel("", SwingConstants.LEFT);
        borrarCuenta.setFont(Fuentes.deNegrita(15));
        borrarCuenta.setForeground(ERROR);
        borrarCuenta.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        this.cancelarEliminar = new JLabel("", SwingConstants.RIGHT);
        cancelarEliminar.setFont(Fuentes.deNegrita(14));
        cancelarEliminar.setForeground(MARRON);
        cancelarEliminar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelarEliminar.setVisible(false);

        this.volver = Estilos.botonTexto("", MARRON, 17);
        this.guardar = Estilos.botonTexto("", CAMPO, 22);
        this.selectorIdioma = Estilos.botonTexto("", CAMPO, 17);
        this.selectorPista = Estilos.botonTexto("", CAMPO, 16);
        this.probarPista = Estilos.botonTexto("", CAMPO, 15);

        this.vistaPrevia = new AvatarPanel("av1", 210);
        this.botonesAvatar = new JButton[8];
        for (int i = 0; i < botonesAvatar.length; i++) {
            String avatarId = "av" + (i + 1);
            JButton boton = new JButton();
            boton.setContentAreaFilled(false);
            boton.setOpaque(false);
            boton.setFocusPainted(false);
            boton.setBorderPainted(true);
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            boton.setToolTipText("Avatar " + (i + 1));
            boton.addActionListener(e -> seleccionarAvatar(avatarId));
            botonesAvatar[i] = boton;
        }

        this.musica = new JSlider(0, 100, 70);
        this.efectos = new JSlider(0, 100, 80);
        for (JSlider slider : new JSlider[]{musica, efectos}) {
            slider.setOpaque(false);
            slider.setUI(new SliderSimple(slider));
        }
        this.checkMusica = new CheckDibujado(MARRON);
        checkMusica.setToolTipText("Música / Music");
        this.checkSilencio = new CheckDibujado(MARRON);
        checkSilencio.setToolTipText("Silenciar / Mute");

        add(titulo);
        add(etiquetaVistaPrevia);
        add(etiquetaAvatares);
        add(etiquetaDatos);
        add(etiquetaAudio);
        add(etiquetaUsuario);
        add(etiquetaRegistro);
        add(etiquetaUltima);
        add(etiquetaNombre);
        add(etiquetaClaveActual);
        add(etiquetaClaveNueva);
        add(etiquetaClaveConfirmar);
        add(etiquetaIdioma);
        add(etiquetaPista);
        add(etiquetaMusica);
        add(etiquetaEfectos);
        add(textoMusicaActiva);
        add(textoSilencio);
        add(valorMusica);
        add(valorEfectos);
        add(vistaPrevia);
        for (JButton boton : botonesAvatar) {
            add(boton);
        }
        add(campoNombre);
        add(campoActual);
        add(campoNueva);
        add(campoConfirmar);
        add(selectorIdioma);
        add(selectorPista);
        add(probarPista);
        add(musica);
        add(efectos);
        add(checkMusica);
        add(checkSilencio);
        add(mensaje);
        add(borrarCuenta);
        add(cancelarEliminar);
        add(guardar);
        add(volver);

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
        guardar.addActionListener(e -> {
            Sonido.efecto("click");
            guardarCambios();
        });
        selectorIdioma.addActionListener(e -> {
            Sonido.efecto("click");
            inglesSeleccionado = !inglesSeleccionado;
            ventana.setIdiomaVista(inglesSeleccionado);
            actualizarSelectorIdioma();
            persistirPreferencias();
        });
        selectorPista.addActionListener(e -> {
            Sonido.efecto("click");
            pistaSeleccionada = (pistaSeleccionada + 1) % Sonido.getTotalPistas();
            actualizarSelectorPista();
            Sonido.vistaPrevia(pistaSeleccionada);
            persistirPreferencias();
        });
        probarPista.addActionListener(e -> {
            Sonido.efecto("click");
            if (!Sonido.isMusicaActiva() || Sonido.isSilenciado()) {
                mostrarMensaje(t("Activa la música y quita el silencio para escuchar la vista previa",
                        "Turn music on and unmute to hear the preview"), true);
                return;
            }
            Sonido.vistaPrevia(pistaSeleccionada);
            mostrarMensaje(t("Reproduciendo vista previa", "Playing preview"), false);
        });
        musica.addChangeListener(e -> {
            if (sincronizando) {
                return;
            }
            Sonido.setVolumenMusica(musica.getValue() / 100.0);
            actualizarValoresVolumen();
        });
        efectos.addChangeListener(e -> {
            if (sincronizando) {
                return;
            }
            Sonido.setVolumenEfectos(efectos.getValue() / 100.0);
            actualizarValoresVolumen();
        });
        MouseAdapter persistirSlider = new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                persistirPreferencias();
            }
        };
        musica.addMouseListener(persistirSlider);
        efectos.addMouseListener(persistirSlider);
        checkMusica.addActionListener(e -> {
            Sonido.setMusicaActiva(checkMusica.isSelected());
            actualizarEstadoControles();
            persistirPreferencias();
        });
        checkSilencio.addActionListener(e -> {
            Sonido.setSilenciado(checkSilencio.isSelected());
            actualizarEstadoControles();
            persistirPreferencias();
        });
        textoMusicaActiva.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                checkMusica.setSelected(!checkMusica.isSelected());
                Sonido.setMusicaActiva(checkMusica.isSelected());
                actualizarEstadoControles();
                persistirPreferencias();
            }
        });
        textoSilencio.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                checkSilencio.setSelected(!checkSilencio.isSelected());
                Sonido.setSilenciado(checkSilencio.isSelected());
                actualizarEstadoControles();
                persistirPreferencias();
            }
        });
        borrarCuenta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (confirmandoBorrado) {
                    eliminarCuenta();
                } else {
                    pedirConfirmacion();
                }
            }
        });
        cancelarEliminar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cancelarBorrado();
            }
        });
    }

    private JLabel crearEtiquetaInfo() {
        JLabel etiqueta = new JLabel("", SwingConstants.LEFT);
        etiqueta.setFont(Fuentes.de(15));
        etiqueta.setForeground(MARRON);
        return etiqueta;
    }

    private JLabel crearEtiquetaCampo() {
        JLabel etiqueta = new JLabel("", SwingConstants.LEFT);
        etiqueta.setFont(Fuentes.de(14));
        etiqueta.setForeground(MARRON_CLARO);
        return etiqueta;
    }

    @Override
    public void refrescar() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        avatarSeleccionado = Usuario.normalizarAvatar(actual.getAvatarId());
        inglesSeleccionado = "en".equals(actual.getIdioma());
        pistaSeleccionada = actual.getPistaMusical();
        confirmandoBorrado = false;
        cancelarEliminar.setVisible(false);

        campoNombre.setText(actual.getNombreCompleto() == null ? "" : actual.getNombreCompleto());
        campoActual.setText("");
        campoNueva.setText("");
        campoConfirmar.setText("");
        sincronizando = true;
        try {
            musica.setValue((int) Math.round(actual.getVolumenMusica() * 100));
            efectos.setValue((int) Math.round(actual.getVolumenEfectos() * 100));
            checkMusica.setSelected(actual.isMusicaActiva());
            checkSilencio.setSelected(actual.isSilenciado());
        } finally {
            sincronizando = false;
        }

        vistaPrevia.setAvatarId(avatarSeleccionado);
        marcarAvatar();
        actualizarSelectorIdioma();
        actualizarSelectorPista();
        actualizarValoresVolumen();
        actualizarEstadoControles();
        actualizarTextos();
        mostrarMensaje("", false);
        Sonido.aplicar(actual);
        reposicionar();
    }

    /** Se invoca al cambiar de idioma desde la propia pantalla. */
    public void aplicarIdioma() {
        inglesSeleccionado = ventana.isIngles();
        actualizarTextos();
        actualizarSelectorIdioma();
    }

    private void actualizarTextos() {
        titulo.setText(t("Configuración", "Settings"));
        volver.setText(t("Volver", "Back"));
        guardar.setText(t("Guardar cambios", "Save changes"));
        etiquetaVistaPrevia.setText(t("Vista previa", "Preview"));
        etiquetaAvatares.setText(t("Elige tu avatar", "Choose your avatar"));
        etiquetaDatos.setText(t("Datos personales", "Personal data"));
        etiquetaAudio.setText(t("Audio e idioma", "Audio and language"));
        etiquetaNombre.setText(t("Nombre completo", "Full name"));
        etiquetaClaveActual.setText(t("Contraseña actual", "Current password"));
        etiquetaClaveNueva.setText(t("Nueva contraseña", "New password"));
        etiquetaClaveConfirmar.setText(t("Confirmar nueva contraseña", "Confirm new password"));
        etiquetaIdioma.setText(t("Idioma", "Language"));
        etiquetaPista.setText(t("Pista del menú y mapa", "Menu and map track"));
        etiquetaMusica.setText(t("Volumen música", "Music volume"));
        etiquetaEfectos.setText(t("Volumen efectos", "Effects volume"));
        textoMusicaActiva.setText(t("Música activa", "Music on"));
        textoSilencio.setText(t("Silenciar todo", "Mute all"));
        probarPista.setText(t("Probar pista", "Preview track"));
        borrarCuenta.setText(confirmandoBorrado
                ? t("Sí, eliminar mi cuenta", "Yes, delete my account")
                : t("Eliminar mi cuenta", "Delete my account"));
        cancelarEliminar.setText(t("Cancelar", "Cancel"));
        cancelarEliminar.setVisible(confirmandoBorrado);
        campoNombre.setToolTipText(t("Nombre completo", "Full name"));
        campoActual.setToolTipText(t("Contraseña actual", "Current password"));
        campoNueva.setToolTipText(t("Mínimo 8 caracteres, mayúscula, minúscula, número y símbolo",
                "At least 8 characters, uppercase, lowercase, number and symbol"));
        campoConfirmar.setToolTipText(t("Repite la nueva contraseña", "Repeat the new password"));
        actualizarDatosPersonales();
    }

    private void actualizarDatosPersonales() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        etiquetaUsuario.setText(t("Usuario: ", "Username: ") + "@" + actual.getNombreUsuario());
        etiquetaRegistro.setText(t("Registro: ", "Registered: ")
                + formato.format(new Date(actual.getFechaRegistro())));
        etiquetaUltima.setText(t("Última sesión: ", "Last session: ")
                + formato.format(new Date(actual.getUltimaSesion())));
    }

    private void actualizarSelectorIdioma() {
        selectorIdioma.setText(inglesSeleccionado ? "English  v" : "Español  v");
    }

    private void actualizarSelectorPista() {
        selectorPista.setText((pistaSeleccionada + 1) + ". "
                + Sonido.getNombrePista(pistaSeleccionada, inglesSeleccionado) + "  v");
    }

    private void actualizarValoresVolumen() {
        valorMusica.setText(musica.getValue() + "%");
        valorEfectos.setText(efectos.getValue() + "%");
    }

    private void actualizarEstadoControles() {
        boolean silencio = checkSilencio.isSelected();
        boolean musicaActiva = checkMusica.isSelected();
        musica.setEnabled(!silencio && musicaActiva);
        efectos.setEnabled(!silencio);
        selectorPista.setEnabled(true);
        probarPista.setEnabled(!silencio && musicaActiva);
    }

    private void seleccionarAvatar(String avatarId) {
        Sonido.efecto("click");
        avatarSeleccionado = Usuario.normalizarAvatar(avatarId);
        vistaPrevia.setAvatarId(avatarSeleccionado);
        marcarAvatar();
        mostrarMensaje(t("Avatar seleccionado. Pulsa Guardar cambios.",
                "Avatar selected. Press Save changes."), false);
    }

    private void marcarAvatar() {
        for (int i = 0; i < botonesAvatar.length; i++) {
            boolean activo = ("av" + (i + 1)).equals(avatarSeleccionado);
            botonesAvatar[i].setBorder(activo
                    ? BorderFactory.createLineBorder(new Color(214, 132, 32), 4)
                    : BorderFactory.createEmptyBorder());
        }
    }

    private void persistirPreferencias() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        actual.setIdioma(inglesSeleccionado ? "en" : "es");
        actual.setPistaMusical(pistaSeleccionada);
        actual.setVolumenMusica(musica.getValue() / 100.0);
        actual.setVolumenEfectos(efectos.getValue() / 100.0);
        actual.setMusicaActiva(checkMusica.isSelected());
        actual.setSilenciado(checkSilencio.isSelected());
        Sonido.setVolumenMusica(actual.getVolumenMusica());
        Sonido.setVolumenEfectos(actual.getVolumenEfectos());
        Sonido.setMusicaActiva(actual.isMusicaActiva());
        Sonido.setSilenciado(actual.isSilenciado());
        Sonido.setPistaMenu(actual.getPistaMusical());
        ventana.guardarUsuario();
        actualizarDatosPersonales();
    }

    private void guardarCambios() {
        Usuario actual = ventana.getUsuario();
        if (actual == null) {
            return;
        }
        String nombreCompleto = campoNombre.getText().trim();
        if (nombreCompleto.isEmpty()) {
            mostrarMensaje(t("El nombre completo no puede quedar vacío",
                    "The full name cannot be empty"), true);
            return;
        }
        String claveActual = new String(campoActual.getPassword());
        String claveNueva = new String(campoNueva.getPassword());
        String claveConfirmar = new String(campoConfirmar.getPassword());
        boolean cambiaClave = !claveActual.isEmpty() || !claveNueva.isEmpty() || !claveConfirmar.isEmpty();
        if (cambiaClave) {
            if (claveActual.isEmpty()) {
                mostrarMensaje(t("Escribe tu contraseña actual", "Enter your current password"), true);
                return;
            }
            if (!PasswordUtil.verificar(claveActual, actual.getSal(), actual.getHashContrasena())) {
                mostrarMensaje(t("La contraseña actual es incorrecta", "The current password is incorrect"), true);
                return;
            }
            if (!PasswordUtil.esContrasenaValida(claveNueva)) {
                mostrarMensaje(t("La nueva contraseña no cumple los requisitos",
                        "The new password does not meet the requirements"), true);
                return;
            }
            if (!claveNueva.equals(claveConfirmar)) {
                mostrarMensaje(t("Las contraseñas nuevas no coinciden",
                        "The new passwords do not match"), true);
                return;
            }
            String sal = PasswordUtil.generarSal();
            actual.setSal(sal);
            actual.setHashContrasena(PasswordUtil.hash(claveNueva, sal));
        }
        actual.setNombreCompleto(nombreCompleto);
        actual.setAvatarId(avatarSeleccionado);
        actual.setIdioma(inglesSeleccionado ? "en" : "es");
        actual.setPistaMusical(pistaSeleccionada);
        actual.setVolumenMusica(musica.getValue() / 100.0);
        actual.setVolumenEfectos(efectos.getValue() / 100.0);
        actual.setMusicaActiva(checkMusica.isSelected());
        actual.setSilenciado(checkSilencio.isSelected());
        Sonido.aplicar(actual);
        ventana.setIngles("en".equals(actual.getIdioma()));
        ventana.guardarUsuario();
        refrescar();
        mostrarMensaje(t("Cambios guardados", "Changes saved"), false);
    }

    private void pedirConfirmacion() {
        Sonido.efecto("click");
        confirmandoBorrado = true;
        borrarCuenta.setText(t("Sí, eliminar mi cuenta", "Yes, delete my account"));
        cancelarEliminar.setVisible(true);
        mostrarMensaje(t("Se borrará todo tu progreso. Esta acción no se puede deshacer.",
                "All your progress will be erased. This cannot be undone."), true);
    }

    private void cancelarBorrado() {
        Sonido.efecto("click");
        confirmandoBorrado = false;
        cancelarEliminar.setVisible(false);
        borrarCuenta.setText(t("Eliminar mi cuenta", "Delete my account"));
        mostrarMensaje("", false);
    }

    private void eliminarCuenta() {
        Sonido.efecto("click");
        if (ventana.eliminarCuenta()) {
            return;
        }
        confirmandoBorrado = false;
        cancelarEliminar.setVisible(false);
        borrarCuenta.setText(t("Eliminar mi cuenta", "Delete my account"));
        mostrarMensaje(t("No se pudo eliminar la cuenta", "Could not delete the account"), true);
    }

    private void mostrarMensaje(String texto, boolean error) {
        mensaje.setText(texto == null ? "" : texto);
        mensaje.setForeground(error ? ERROR : EXITO);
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

        titulo.setFont(Fuentes.deNegrita(tam(34, escala)));
        titulo.setBounds(ex(260, escala, offsetX), ey(20, escala, offsetY), tam(780, escala), tam(72, escala));
        volver.setFont(Fuentes.deNegrita(tam(16, escala)));
        volver.setBounds(ex(48, escala, offsetX), ey(24, escala, offsetY), tam(190, escala), tam(64, escala));

        etiquetaVistaPrevia.setFont(Fuentes.deNegrita(tam(20, escala)));
        etiquetaVistaPrevia.setBounds(ex(70, escala, offsetX), ey(148, escala, offsetY), tam(260, escala), tam(30, escala));
        int previo = tam(210, escala);
        vistaPrevia.setBounds(ex(200, escala, offsetX) - previo / 2,
                ey(300, escala, offsetY) - previo / 2, previo, previo);

        etiquetaAvatares.setFont(Fuentes.deNegrita(tam(20, escala)));
        etiquetaAvatares.setBounds(ex(600, escala, offsetX), ey(140, escala, offsetY), tam(900, escala), tam(30, escala));
        int anchoSlot = tam(170, escala);
        int altoSlot = tam(146, escala);
        for (int i = 0; i < botonesAvatar.length; i++) {
            int fila = i / 4;
            int columna = i % 4;
            int cx = ex(AVATAR_X[columna], escala, offsetX);
            int cy = ey(AVATAR_Y[fila], escala, offsetY);
            botonesAvatar[i].setBounds(cx - anchoSlot / 2, cy - altoSlot / 2, anchoSlot, altoSlot);
            botonesAvatar[i].setIcon(RecursosVisuales.iconoSinFondo("av" + (i + 1) + ".png",
                    anchoSlot - tam(16, escala), altoSlot - tam(16, escala)));
        }

        etiquetaDatos.setFont(Fuentes.deNegrita(tam(21, escala)));
        etiquetaDatos.setBounds(ex(72, escala, offsetX), ey(535, escala, offsetY), tam(480, escala), tam(30, escala));
        etiquetaAudio.setFont(Fuentes.deNegrita(tam(21, escala)));
        etiquetaAudio.setBounds(ex(612, escala, offsetX), ey(535, escala, offsetY), tam(500, escala), tam(30, escala));

        etiquetaUsuario.setFont(Fuentes.de(tam(14, escala)));
        etiquetaUsuario.setBounds(ex(72, escala, offsetX), ey(570, escala, offsetY), tam(486, escala), tam(22, escala));
        etiquetaRegistro.setFont(Fuentes.de(tam(14, escala)));
        etiquetaRegistro.setBounds(ex(72, escala, offsetX), ey(594, escala, offsetY), tam(486, escala), tam(22, escala));
        etiquetaUltima.setFont(Fuentes.de(tam(14, escala)));
        etiquetaUltima.setBounds(ex(72, escala, offsetX), ey(618, escala, offsetY), tam(486, escala), tam(22, escala));

        etiquetaNombre.setFont(Fuentes.de(tam(13, escala)));
        etiquetaNombre.setBounds(ex(72, escala, offsetX), ey(650, escala, offsetY), tam(486, escala), tam(18, escala));
        campoNombre.setFont(Fuentes.de(tam(15, escala)));
        campoNombre.setBounds(ex(72, escala, offsetX), ey(668, escala, offsetY), tam(486, escala), tam(30, escala));
        etiquetaClaveActual.setFont(Fuentes.de(tam(13, escala)));
        etiquetaClaveActual.setBounds(ex(72, escala, offsetX), ey(704, escala, offsetY), tam(220, escala), tam(18, escala));
        campoActual.setFont(Fuentes.de(tam(15, escala)));
        campoActual.setBounds(ex(72, escala, offsetX), ey(722, escala, offsetY), tam(230, escala), tam(28, escala));
        etiquetaClaveNueva.setFont(Fuentes.de(tam(13, escala)));
        etiquetaClaveNueva.setBounds(ex(320, escala, offsetX), ey(704, escala, offsetY), tam(240, escala), tam(18, escala));
        campoNueva.setFont(Fuentes.de(tam(15, escala)));
        campoNueva.setBounds(ex(320, escala, offsetX), ey(722, escala, offsetY), tam(238, escala), tam(28, escala));
        etiquetaClaveConfirmar.setFont(Fuentes.de(tam(13, escala)));
        etiquetaClaveConfirmar.setBounds(ex(72, escala, offsetX), ey(758, escala, offsetY), tam(300, escala), tam(18, escala));
        campoConfirmar.setFont(Fuentes.de(tam(15, escala)));
        campoConfirmar.setBounds(ex(72, escala, offsetX), ey(776, escala, offsetY), tam(300, escala), tam(28, escala));

        borrarCuenta.setFont(Fuentes.deNegrita(tam(14, escala)));
        borrarCuenta.setBounds(ex(72, escala, offsetX), ey(832, escala, offsetY), tam(250, escala), tam(24, escala));
        cancelarEliminar.setFont(Fuentes.deNegrita(tam(13, escala)));
        cancelarEliminar.setBounds(ex(330, escala, offsetX), ey(832, escala, offsetY), tam(220, escala), tam(24, escala));

        etiquetaIdioma.setFont(Fuentes.de(tam(14, escala)));
        etiquetaIdioma.setBounds(ex(612, escala, offsetX), ey(575, escala, offsetY), tam(120, escala), tam(30, escala));
        selectorIdioma.setFont(Fuentes.deNegrita(tam(15, escala)));
        selectorIdioma.setBounds(ex(730, escala, offsetX), ey(570, escala, offsetY), tam(260, escala), tam(34, escala));

        etiquetaPista.setFont(Fuentes.de(tam(14, escala)));
        etiquetaPista.setBounds(ex(612, escala, offsetX), ey(617, escala, offsetY), tam(120, escala), tam(30, escala));
        selectorPista.setFont(Fuentes.deNegrita(tam(14, escala)));
        selectorPista.setBounds(ex(730, escala, offsetX), ey(612, escala, offsetY), tam(400, escala), tam(34, escala));
        probarPista.setFont(Fuentes.deNegrita(tam(14, escala)));
        probarPista.setBounds(ex(1150, escala, offsetX), ey(612, escala, offsetY), tam(390, escala), tam(34, escala));

        etiquetaMusica.setFont(Fuentes.de(tam(14, escala)));
        etiquetaMusica.setBounds(ex(612, escala, offsetX), ey(660, escala, offsetY), tam(140, escala), tam(26, escala));
        musica.setBounds(ex(755, escala, offsetX), ey(655, escala, offsetY), tam(650, escala), tam(30, escala));
        valorMusica.setFont(Fuentes.deNegrita(tam(14, escala)));
        valorMusica.setBounds(ex(1420, escala, offsetX), ey(660, escala, offsetY), tam(70, escala), tam(26, escala));

        etiquetaEfectos.setFont(Fuentes.de(tam(14, escala)));
        etiquetaEfectos.setBounds(ex(612, escala, offsetX), ey(700, escala, offsetY), tam(140, escala), tam(26, escala));
        efectos.setBounds(ex(755, escala, offsetX), ey(695, escala, offsetY), tam(650, escala), tam(30, escala));
        valorEfectos.setFont(Fuentes.deNegrita(tam(14, escala)));
        valorEfectos.setBounds(ex(1420, escala, offsetX), ey(700, escala, offsetY), tam(70, escala), tam(26, escala));

        checkMusica.setBounds(ex(755, escala, offsetX), ey(742, escala, offsetY), tam(32, escala), tam(30, escala));
        textoMusicaActiva.setBounds(ex(793, escala, offsetX), ey(744, escala, offsetY), tam(160, escala), tam(26, escala));
        checkSilencio.setBounds(ex(1040, escala, offsetX), ey(742, escala, offsetY), tam(32, escala), tam(30, escala));
        textoSilencio.setBounds(ex(1078, escala, offsetX), ey(744, escala, offsetY), tam(200, escala), tam(26, escala));

        guardar.setFont(Fuentes.deNegrita(tam(21, escala)));
        guardar.setBounds(ex(1150, escala, offsetX), ey(800, escala, offsetY), tam(390, escala), tam(52, escala));

        mensaje.setFont(Fuentes.de(tam(14, escala)));
        mensaje.setBounds(ex(612, escala, offsetX), ey(862, escala, offsetY), tam(980, escala), tam(30, escala));
        reposicionarEtiquetasInfo(escala, offsetX, offsetY);
    }

    private void reposicionarEtiquetasInfo(double escala, double offsetX, double offsetY) {
        // Mantiene el mismo estilo de fuente al redimensionar.
        etiquetaUsuario.setFont(Fuentes.de(tam(14, escala)));
        etiquetaRegistro.setFont(Fuentes.de(tam(14, escala)));
        etiquetaUltima.setFont(Fuentes.de(tam(14, escala)));
    }

    private int ex(double imagenX, double escala, double offsetX) {
        return (int) Math.round(offsetX + imagenX * escala);
    }

    private int ey(double imagenY, double escala, double offsetY) {
        return (int) Math.round(offsetY + imagenY * escala);
    }

    private int tam(double imagen, double escala) {
        return Math.max(8, (int) Math.round(imagen * escala));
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
        int radio = Math.max(12, tam(28, escala));
        // Paneles translucidos para que los controles se lean sobre el fondo.
        g2.setColor(new Color(255, 250, 236, 205));
        g2.fillRoundRect(ex(50, escala, offsetX), ey(522, escala, offsetY),
                tam(520, escala), tam(390, escala), radio, radio);
        g2.fillRoundRect(ex(590, escala, offsetX), ey(522, escala, offsetY),
                tam(988, escala), tam(390, escala), radio, radio);
        g2.setColor(new Color(178, 128, 70, 170));
        g2.setStroke(new BasicStroke(Math.max(1f, (float) tam(2, escala))));
        g2.drawRoundRect(ex(50, escala, offsetX), ey(522, escala, offsetY),
                tam(520, escala), tam(390, escala), radio, radio);
        g2.drawRoundRect(ex(590, escala, offsetX), ey(522, escala, offsetY),
                tam(988, escala), tam(390, escala), radio, radio);
        // Marco de la vista previa.
        int previo = tam(230, escala);
        int px = ex(200, escala, offsetX) - previo / 2;
        int py = ey(300, escala, offsetY) - previo / 2;
        g2.setColor(new Color(255, 250, 236, 120));
        g2.fillOval(px, py, previo, previo);
        g2.setColor(new Color(178, 128, 70, 160));
        g2.drawOval(px, py, previo, previo);
        g2.dispose();
    }
}
