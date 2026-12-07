package sokoban;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class PantallaLogin extends Pantalla {
    private static final int IMG_ANCHO = 1312;
    private static final int IMG_ALTO = 1199;
    private static final Color TEXTO_CAMPO = new Color(74, 44, 18);

    private final JLabel mensaje;
    private final JTextField usuario;
    private final JPasswordField contrasena;
    private final CheckDibujado mostrar;
    private final JLabel textoMostrar;
    private final JButton ingresar;
    private final JButton crear;
    private final JButton salir;
    private final JButton idioma;

    public PantallaLogin(VentanaPrincipal ventana) {
        super(ventana, "login");
        setFondo("bg_p_inicial.jpeg", 55);
        setLayout(null);

        this.usuario = new JTextField();
        Estilos.estiloCampo(usuario, 22, TEXTO_CAMPO);
        this.contrasena = new JPasswordField();
        Estilos.estiloCampo(contrasena, 22, TEXTO_CAMPO);
        this.mostrar = new CheckDibujado(TEXTO_CAMPO);
        this.textoMostrar = new JLabel();
        textoMostrar.setFont(Fuentes.de(17));
        textoMostrar.setForeground(Estilos.CREMA_TEXTO);
        textoMostrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        this.mensaje = new JLabel("", JLabel.CENTER);
        mensaje.setFont(Fuentes.de(16));
        this.ingresar = Estilos.botonTexto("", TEXTO_CAMPO, 23);
        this.crear = Estilos.botonTexto("", TEXTO_CAMPO, 23);
        this.salir = Estilos.botonTexto("", Estilos.CREMA_TEXTO, 17);
        this.idioma = Estilos.botonTexto("", Estilos.CREMA_TEXTO, 17);

        add(usuario);
        add(contrasena);
        add(mostrar);
        add(textoMostrar);
        add(mensaje);
        add(ingresar);
        add(crear);
        add(salir);
        add(idioma);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                reposicionar();
            }
        });
        mostrar.addActionListener(e -> actualizarEcho());
        textoMostrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrar.setSelected(!mostrar.isSelected());
                actualizarEcho();
            }
        });
        ingresar.addActionListener(e -> {
            Sonido.efecto("click");
            ingresar();
        });
        crear.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.mostrarRegistro();
        });
        salir.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.salir();
        });
        idioma.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.setIdiomaLogin(!ventana.isIngles());
        });
        contrasena.addActionListener(e -> ingresar());
    }

    @Override
    public void refrescar() {
        textoMostrar.setText(t("Mostrar contraseña", "Show password"));
        ingresar.setText(t("Ingresar", "Log in"));
        crear.setText(t("Crear cuenta", "Create account"));
        salir.setText(t("Salir", "Exit"));
        idioma.setText(t("English", "Español"));
        usuario.setToolTipText(t("Nombre de usuario", "Username"));
        contrasena.setToolTipText(t("Contraseña", "Password"));
        actualizarEcho();
        reposicionar();
    }

    public void limpiar() {
        usuario.setText("");
        contrasena.setText("");
        mostrar.setSelected(false);
        mensaje.setText("");
        actualizarEcho();
    }

    private void actualizarEcho() {
        contrasena.setEchoChar(mostrar.isSelected() ? (char) 0 : '*');
    }

    private void ingresar() {
        String nombre = usuario.getText().trim();
        String clave = new String(contrasena.getPassword());
        if (nombre.isEmpty() || clave.isEmpty()) {
            mostrarMensaje(t("Completa todos los campos", "Complete all fields"), true);
            return;
        }
        if (!GestorUsuarios.existe(nombre)) {
            mostrarMensaje(t("El usuario no existe", "The user does not exist"), true);
            return;
        }
        Usuario autenticado = GestorUsuarios.autenticar(nombre, clave);
        if (autenticado == null) {
            mostrarMensaje(t("Contraseña incorrecta", "Incorrect password"), true);
            return;
        }
        mostrarMensaje("", false);
        ventana.iniciarSesion(autenticado);
    }

    private void mostrarMensaje(String texto, boolean error) {
        mensaje.setText(texto);
        mensaje.setForeground(error ? new Color(170, 40, 30) : new Color(28, 110, 55));
    }

    private void reposicionar() {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        double escala = escalaPanel();
        int px = panelX();
        int py = panelY();

        usuario.setBounds(mx(405, escala, px), my(330, escala, py), ms(610, escala), ms(96, escala));
        contrasena.setBounds(mx(405, escala, px), my(500, escala, py), ms(595, escala), ms(90, escala));
        mostrar.setBounds(mx(292, escala, px), my(641, escala, py), ms(62, escala), ms(60, escala));
        textoMostrar.setBounds(mx(380, escala, px), my(646, escala, py), ms(430, escala), ms(50, escala));
        ingresar.setBounds(mx(293, escala, px), my(730, escala, py), ms(764, escala), ms(118, escala));
        crear.setBounds(mx(292, escala, px), my(882, escala, py), ms(769, escala), ms(106, escala));
        mensaje.setBounds(mx(220, escala, px), my(1000, escala, py), ms(872, escala), ms(48, escala));

        salir.setBounds(getWidth() - 130, getHeight() - 46, 110, 34);
        idioma.setBounds(20, getHeight() - 46, 150, 34);
    }

    private double escalaPanel() {
        return Math.min(getHeight() * 0.745 / IMG_ALTO, getWidth() * 0.58 / IMG_ANCHO);
    }

    private int panelX() {
        return Math.max(10, (int) Math.round(getWidth() * 0.015));
    }

    private int panelY() {
        return (int) Math.round(getHeight() * 0.23);
    }

    private int mx(double imagenX, double escala, int px) {
        return px + (int) Math.round(imagenX * escala);
    }

    private int my(double imagenY, double escala, int py) {
        return py + (int) Math.round(imagenY * escala);
    }

    private int ms(double imagen, double escala) {
        return (int) Math.round(imagen * escala);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        double escala = escalaPanel();
        int ancho = (int) Math.round(IMG_ANCHO * escala);
        int alto = (int) Math.round(IMG_ALTO * escala);
        ImageIcon panel = RecursosVisuales.icono("login_sin_fondo.png");
        if (panel == null || ancho <= 0 || alto <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Image imagen = panel.getImage();
        g2.drawImage(imagen, panelX(), panelY(), ancho, alto, this);
        g2.dispose();
    }
}
