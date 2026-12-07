package sokoban;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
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
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

public class PantallaComic extends Pantalla {
    private final String[] rutas;
    private final Runnable alContinuar;
    private final JLabel indicador;
    private final JButton saltar;
    private final JPanel barra;
    private ImageIcon[] imagenes;
    private int indice;
    private boolean continuado;

    public PantallaComic(VentanaPrincipal ventana, String nombre, String[] rutas, Runnable alContinuar) {
        super(ventana, nombre);
        this.rutas = rutas;
        this.alContinuar = alContinuar;
        this.indicador = new JLabel("", SwingConstants.CENTER);
        this.indicador.setFont(Fuentes.deNegrita(17));
        this.indicador.setForeground(Color.WHITE);
        this.indicador.setOpaque(true);
        this.indicador.setBackground(new Color(0, 0, 0, 120));
        this.saltar = Estilos.boton("");
        this.saltar.setFont(Fuentes.deNegrita(15));
        this.saltar.setBorder(BorderFactory.createEmptyBorder(8, 26, 8, 26));
        this.barra = new JPanel(new BorderLayout(12, 0));
        this.barra.setOpaque(true);
        this.barra.setBackground(new Color(28, 20, 12));
        this.barra.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        this.barra.add(indicador, BorderLayout.CENTER);
        this.barra.add(saltar, BorderLayout.EAST);
        add(barra, BorderLayout.SOUTH);
        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                avanzar();
            }
        });
        saltar.addActionListener(e -> {
            Sonido.efecto("click");
            continuar();
        });
        InputMap entrada = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = getActionMap();
        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "avanzar");
        entrada.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "avanzar");
        acciones.put("avanzar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                avanzar();
            }
        });
    }

    @Override
    public void mostrar() {
        imagenes = new ImageIcon[rutas.length];
        for (int i = 0; i < rutas.length; i++) {
            imagenes[i] = RecursosVisuales.icono(rutas[i]);
        }
        indice = 0;
        continuado = false;
        super.mostrar();
        requestFocusInWindow();
    }

    @Override
    public void refrescar() {
        int total = imagenes == null ? rutas.length : imagenes.length;
        indicador.setText(t("Clic o ESPACIO para seguir", "Click or SPACE to continue")
                + " (" + (indice + 1) + "/" + total + ")");
        saltar.setText(t("Saltar", "Skip"));
        repaint();
    }

    private void avanzar() {
        int total = imagenes == null ? 0 : imagenes.length;
        if (indice < total - 1) {
            indice++;
            Sonido.efecto("click");
            refrescar();
        } else {
            continuar();
        }
    }

    private void continuar() {
        if (continuado) {
            return;
        }
        continuado = true;
        if (alContinuar != null) {
            alContinuar.run();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(35, 25, 18));
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (imagenes == null || imagenes.length == 0 || indice < 0 || indice >= imagenes.length) {
            g2.dispose();
            return;
        }
        ImageIcon icono = imagenes[indice];
        if (icono == null) {
            g2.dispose();
            return;
        }
        Image imagen = icono.getImage();
        int anchoImagen = imagen.getWidth(null);
        int altoImagen = imagen.getHeight(null);
        if (anchoImagen <= 0 || altoImagen <= 0) {
            g2.dispose();
            return;
        }
        int margen = Math.max(12, getWidth() / 80);
        int altoBarra = barra.getHeight() > 0 ? barra.getHeight() : 58;
        int anchoDisponible = getWidth() - margen * 2;
        int altoDisponible = getHeight() - margen * 2 - altoBarra;
        if (anchoDisponible <= 0 || altoDisponible <= 0) {
            g2.dispose();
            return;
        }
        double escala = Math.min((double) anchoDisponible / anchoImagen, (double) altoDisponible / altoImagen);
        int ancho = (int) Math.round(anchoImagen * escala);
        int alto = (int) Math.round(altoImagen * escala);
        int x = (getWidth() - ancho) / 2;
        int y = margen + (altoDisponible - alto) / 2;
        g2.setColor(new Color(15, 10, 6, 120));
        g2.fillRoundRect(x + 6, y + 8, ancho, alto, 20, 20);
        g2.setColor(new Color(250, 240, 220));
        g2.fillRoundRect(x - 5, y - 5, ancho + 10, alto + 10, 20, 20);
        g2.drawImage(imagen, x, y, ancho, alto, this);
        g2.dispose();
    }
}
