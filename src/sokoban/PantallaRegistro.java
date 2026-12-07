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
import java.io.IOException;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class PantallaRegistro extends Pantalla {
    private static final int IMG_ANCHO = 1358;
    private static final int IMG_ALTO = 1159;
    private static final Color TEXTO_CAMPO = new Color(74, 44, 18);

    private final JLabel mensaje;
    private final JTextField usuario;
    private final JTextField nombre;
    private final JPasswordField contrasena;
    private final JPasswordField confirmar;
    private final CheckDibujado mostrar;
    private final JLabel textoMostrar;
    private final JLabel[] requisitos;
    private final JButton registrar;
    private final JButton volver;

    public PantallaRegistro(VentanaPrincipal ventana) {
        super(ventana, "registro");
        setFondo("bg_p_inicial.jpeg", 55);
        setLayout(null);
        this.mensaje = new JLabel("", JLabel.CENTER);
        mensaje.setFont(Fuentes.de(16));
        this.usuario = new JTextField();
        this.nombre = new JTextField();
        this.contrasena = new JPasswordField();
        this.confirmar = new JPasswordField();
        for (JTextField campo : new JTextField[]{usuario, nombre, contrasena, confirmar}) {
            Estilos.estiloCampo(campo, 22, TEXTO_CAMPO);
        }
        this.mostrar = new CheckDibujado(TEXTO_CAMPO);
        this.textoMostrar = new JLabel();
        textoMostrar.setFont(Fuentes.de(17));
        textoMostrar.setForeground(Estilos.CREMA_TEXTO);
        textoMostrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        this.requisitos = new JLabel[5];
        for (int i = 0; i < requisitos.length; i++) {
            requisitos[i] = new JLabel();
            requisitos[i].setFont(Fuentes.de(13));
            requisitos[i].setForeground(Estilos.MARRON);
        }
        this.registrar = Estilos.botonTexto("", TEXTO_CAMPO, 22);
        this.volver = Estilos.botonTexto("", TEXTO_CAMPO, 22);

        add(mensaje);
        add(usuario);
        add(nombre);
        add(contrasena);
        add(confirmar);
        add(mostrar);
        add(textoMostrar);
        for (JLabel requisito : requisitos) {
            add(requisito);
        }
        add(registrar);
        add(volver);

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
        registrar.addActionListener(e -> {
            Sonido.efecto("click");
            registrar();
        });
        volver.addActionListener(e -> {
            Sonido.efecto("click");
            ventana.atras();
        });
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarChecklist();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarChecklist();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarChecklist();
            }
        };
        contrasena.getDocument().addDocumentListener(listener);
        confirmar.getDocument().addDocumentListener(listener);
    }

    @Override
    public void refrescar() {
        textoMostrar.setText(t("Mostrar contraseñas", "Show passwords"));
        registrar.setText(t("Registrarme", "Register"));
        volver.setText(t("Volver", "Back"));
        usuario.setToolTipText(t("Nombre de usuario", "Username"));
        nombre.setToolTipText(t("Nombre completo", "Full name"));
        contrasena.setToolTipText(t("Contraseña", "Password"));
        confirmar.setToolTipText(t("Confirmar contraseña", "Confirm password"));
        actualizarChecklist();
        actualizarEcho();
        reposicionar();
    }

    public void limpiar() {
        usuario.setText("");
        nombre.setText("");
        contrasena.setText("");
        confirmar.setText("");
        mostrar.setSelected(false);
        mensaje.setText("");
        actualizarChecklist();
        actualizarEcho();
    }

    private void actualizarEcho() {
        char eco = mostrar.isSelected() ? (char) 0 : '*';
        contrasena.setEchoChar(eco);
        confirmar.setEchoChar(eco);
    }

    private void actualizarChecklist() {
        String clave = new String(contrasena.getPassword());
        actualizarRequisito(0, clave.length() >= 8, "Mínimo 8 caracteres", "At least 8 characters");
        actualizarRequisito(1, clave.chars().anyMatch(Character::isUpperCase), "Una mayúscula", "One uppercase letter");
        actualizarRequisito(2, clave.chars().anyMatch(Character::isLowerCase), "Una minúscula", "One lowercase letter");
        actualizarRequisito(3, clave.chars().anyMatch(Character::isDigit), "Un número", "One number");
        actualizarRequisito(4, clave.chars().anyMatch(c -> !Character.isLetterOrDigit(c)), "Un símbolo", "One symbol");
    }

    private void actualizarRequisito(int indice, boolean cumple, String espanol, String ingles) {
        requisitos[indice].setText((cumple ? "\u2714  " : "\u2718  ") + t(espanol, ingles));
        requisitos[indice].setForeground(cumple ? new Color(32, 120, 60) : new Color(150, 95, 45));
    }

    private void registrar() {
        String nombreUsuario = usuario.getText().trim();
        String nombreCompleto = nombre.getText().trim();
        String clave = new String(contrasena.getPassword());
        String confirmacion = new String(confirmar.getPassword());
        if (nombreUsuario.isEmpty() || nombreCompleto.isEmpty() || clave.isEmpty() || confirmacion.isEmpty()) {
            mostrarMensaje(t("Completa todos los campos", "Complete all fields"), true);
            return;
        }
        if (!PasswordUtil.esUsuarioValido(nombreUsuario)) {
            mostrarMensaje(t("Usuario inválido: 3 a 20 letras, números o guion bajo",
                    "Invalid username: 3 to 20 letters, numbers or underscore"), true);
            return;
        }
        if (GestorUsuarios.existe(nombreUsuario)) {
            mostrarMensaje(t("Ese nombre de usuario ya existe", "That username already exists"), true);
            return;
        }
        if (!PasswordUtil.esContrasenaValida(clave)) {
            mostrarMensaje(t("La contraseña no cumple los requisitos", "The password does not meet the requirements"), true);
            return;
        }
        if (!clave.equals(confirmacion)) {
            mostrarMensaje(t("Las contraseñas no coinciden", "Passwords do not match"), true);
            return;
        }
        try {
            Usuario nuevo = GestorUsuarios.registrar(nombreUsuario, nombreCompleto, clave);
            nuevo.setIdioma(ventana.isIngles() ? "en" : "es");
            GestorUsuarios.guardar(nuevo);
            mostrarMensaje("", false);
            ventana.iniciarSesion(nuevo);
        } catch (IOException e) {
            mostrarMensaje(t("No se pudo crear la cuenta", "Could not create the account"), true);
        }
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

        usuario.setBounds(mx(425, escala, px), my(202, escala, py), ms(575, escala), ms(70, escala));
        nombre.setBounds(mx(425, escala, px), my(324, escala, py), ms(575, escala), ms(70, escala));
        contrasena.setBounds(mx(425, escala, px), my(440, escala, py), ms(575, escala), ms(70, escala));
        confirmar.setBounds(mx(425, escala, px), my(557, escala, py), ms(575, escala), ms(66, escala));
        mostrar.setBounds(mx(342, escala, px), my(660, escala, py), ms(52, escala), ms(48, escala));
        textoMostrar.setBounds(mx(462, escala, px), my(660, escala, py), ms(440, escala), ms(48, escala));

        for (int i = 0; i < requisitos.length; i++) {
            requisitos[i].setBounds(mx(402, escala, px), my(745 + i * 28, escala, py),
                    ms(610, escala), ms(27, escala));
        }

        registrar.setBounds(mx(320, escala, px), my(938, escala, py), ms(341, escala), ms(105, escala));
        volver.setBounds(mx(702, escala, px), my(938, escala, py), ms(340, escala), ms(105, escala));
        mensaje.setBounds(mx(280, escala, px), my(1053, escala, py), ms(798, escala), ms(46, escala));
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
        ImageIcon panel = RecursosVisuales.icono("crear cuenta.png");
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
