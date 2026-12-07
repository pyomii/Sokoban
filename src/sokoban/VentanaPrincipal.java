package sokoban;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.Stack;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class VentanaPrincipal extends JFrame {
    private final CardLayout tarjetas;
    private final JPanel contenedor;
    private final Stack<Pantalla> pilaNavegacion;
    private final PantallaLogin login;
    private final PantallaRegistro registro;
    private final PantallaMenu menu;
    private final PantallaPartidas partidas;
    private final PantallaMapa mapa;
    private final PantallaConfiguracion configuracion;
    private final PantallaEstadisticas estadisticas;

    private Pantalla actual;
    private Usuario usuario;
    private boolean ingles;
    private boolean idiomaElegido;
    private int ranuraActual = 1;

    public VentanaPrincipal() {
        super("Sokoban");
        this.tarjetas = new CardLayout();
        this.contenedor = new JPanel(tarjetas);
        this.pilaNavegacion = new Stack<>();
        this.contenedor.setBackground(Estilos.FONDO);

        this.login = new PantallaLogin(this);
        this.registro = new PantallaRegistro(this);
        this.menu = new PantallaMenu(this);
        this.partidas = new PantallaPartidas(this);
        this.mapa = new PantallaMapa(this);
        this.configuracion = new PantallaConfiguracion(this);
        this.estadisticas = new PantallaEstadisticas(this);

        agregar(login);
        agregar(registro);
        agregar(menu);
        agregar(partidas);
        agregar(mapa);
        agregar(configuracion);
        agregar(estadisticas);
        setContentPane(contenedor);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(980, 640));
        setSize(1166, 685);
        setLocationRelativeTo(null);
        ImageIcon icono = RecursosVisuales.icono("av1.png");
        if (icono == null) {
            icono = RecursosVisuales.icono("cajita.png");
        }
        if (icono != null) {
            setIconImage(icono.getImage());
        }
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
        reemplazar(login);
        Sonido.actualizarMusica();
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public boolean isIngles() {
        return ingles;
    }

    public void setIngles(boolean ingles) {
        this.ingles = ingles;
        if (actual != null) {
            actual.refrescar();
        }
    }

    /** Cambia el idioma de la vista actual sin guardar todavia en el perfil. */
    public void setIdiomaVista(boolean ingles) {
        this.ingles = ingles;
        if (actual instanceof PantallaConfiguracion) {
            ((PantallaConfiguracion) actual).aplicarIdioma();
        } else if (actual != null) {
            actual.refrescar();
        }
    }

    public void setIdiomaLogin(boolean ingles) {
        this.ingles = ingles;
        this.idiomaElegido = true;
        if (actual != null) {
            actual.refrescar();
        }
    }

    public int getRanuraActual() {
        return ranuraActual;
    }

    public void setRanuraActual(int ranura) {
        this.ranuraActual = Math.max(1, Math.min(ranura, ArchivosSokoban.MAX_RANURAS));
    }

    public Partida getPartidaActual() {
        if (usuario == null) {
            return null;
        }
        return ArchivosSokoban.cargar(GestorUsuarios.carpetaPartida(usuario.getNombreUsuario()), ranuraActual);
    }

    public void irA(Pantalla pantalla) {
        if (pantalla == actual) {
            pantalla.mostrar();
            return;
        }
        if (actual != null) {
            boolean eraJuego = actual instanceof PantallaJuego;
            if (!eraJuego) {
                pilaNavegacion.push(actual);
            }
            cerrarActual(eraJuego);
        }
        mostrarPantalla(pantalla);
    }

    public void reemplazar(Pantalla pantalla) {
        boolean eraJuego = actual instanceof PantallaJuego;
        cerrarActual(eraJuego);
        pilaNavegacion.clear();
        mostrarPantalla(pantalla);
    }

    public void atras() {
        if (pilaNavegacion.empty()) {
            if (actual == mapa) {
                reemplazarMenu();
            }
            return;
        }
        boolean eraJuego = actual instanceof PantallaJuego;
        cerrarActual(eraJuego);
        mostrarPantalla(pilaNavegacion.pop());
    }

    public void volverAlMapa() {
        cerrarActual(actual instanceof PantallaJuego);
        actual = null;
        while (!pilaNavegacion.empty()) {
            Pantalla pantalla = pilaNavegacion.pop();
            if (pantalla == mapa) {
                mapa.refrescar();
                mostrarPantalla(mapa);
                return;
            }
        }
        mapa.refrescar();
        reemplazar(mapa);
    }

    public void reemplazarMenu() {
        reemplazar(menu);
    }

    public void mostrarRegistro() {
        registro.limpiar();
        irA(registro);
    }

    public void mostrarPartidas() {
        if (usuario == null) {
            return;
        }
        partidas.refrescar();
        irA(partidas);
    }

    public void nuevaPartida(int ranura) {
        if (usuario == null) {
            return;
        }
        ranuraActual = Math.max(1, Math.min(ranura, ArchivosSokoban.MAX_RANURAS));
        try {
            Partida partida = new Partida();
            partida.setNombreRanura("Ranura " + ranuraActual);
            ArchivosSokoban.guardar(GestorUsuarios.carpetaPartida(usuario.getNombreUsuario()),
                    ranuraActual, partida);
        } catch (IOException e) {
            partidas.mostrarError(t("No se pudo crear la partida", "Could not create the game"));
            return;
        }
        usuario.registrarInicioPartida();
        guardarUsuario();
        abrirIntroduccionSiHaceFalta();
    }

    public void continuarPartida(int ranura) {
        if (usuario == null) {
            return;
        }
        ranuraActual = Math.max(1, Math.min(ranura, ArchivosSokoban.MAX_RANURAS));
        if (!ArchivosSokoban.existe(GestorUsuarios.carpetaPartida(usuario.getNombreUsuario()), ranuraActual)) {
            mostrarPartidas();
            return;
        }
        mapa.refrescar();
        reemplazar(mapa);
    }

    private void abrirIntroduccionSiHaceFalta() {
        if (!usuario.isIntroVisto()) {
            usuario.setIntroVisto(true);
            guardarUsuario();
            PantallaComic intro = new PantallaComic(this, "comic_intro",
                    new String[]{"c_inicio1.png", "c_inicio2.png", "c_inicio3.png", "c_inicio4.png"},
                    () -> {
                        mapa.refrescar();
                        reemplazar(mapa);
                    });
            agregar(intro);
            reemplazar(intro);
            return;
        }
        mapa.refrescar();
        reemplazar(mapa);
    }

    public void irAlMapa() {
        mapa.refrescar();
        if (actual instanceof PantallaMensajeFinal) {
            reemplazar(mapa);
            pilaNavegacion.push(menu);
            return;
        }
        irA(mapa);
    }

    public void irAConfiguracion() {
        configuracion.refrescar();
        irA(configuracion);
    }

    public void irAEstadisticas() {
        estadisticas.refrescar();
        irA(estadisticas);
    }

    /** El boton Jugar del menu abre el selector de ranuras. */
    public void iniciarJuegoDesdeMenu() {
        mostrarPartidas();
    }

    public void abrirNivel(int numero) {
        if (usuario == null) {
            return;
        }
        Partida partida = getPartidaActual();
        if (partida == null) {
            mostrarPartidas();
            return;
        }
        int desbloqueado = Math.max(1, Math.min(partida.getNivelDesbloqueado(), Niveles.total()));
        if (numero < 1 || numero > desbloqueado) {
            return;
        }
        PantallaJuego juego = new PantallaJuego(this, usuario, ranuraActual, numero);
        agregar(juego);
        irA(juego);
    }

    public void jugarNivel(int numero, boolean reanudar) {
        if (usuario == null) {
            return;
        }
        PantallaJuego juego = new PantallaJuego(this, usuario, ranuraActual, numero, reanudar);
        agregar(juego);
        reemplazar(juego);
    }

    public void mostrarResultado(ResultadoNivel resultado) {
        PantallaResultado pantalla = new PantallaResultado(this, resultado);
        agregar(pantalla);
        reemplazar(pantalla);
    }

    public void mostrarComicFinal() {
        PantallaComic outro = new PantallaComic(this, "comic_outro",
                new String[]{"c_final1.png", "c_final2.png", "c_final3.png", "c_final4.png"}, () -> {
            PantallaMensajeFinal finalPantalla = new PantallaMensajeFinal(this);
            agregar(finalPantalla);
            reemplazar(finalPantalla);
        });
        agregar(outro);
        reemplazar(outro);
    }

    public void iniciarSesion(Usuario usuario) {
        this.usuario = usuario;
        usuario.registrarSesion();
        if (idiomaElegido) {
            usuario.setIdioma(ingles ? "en" : "es");
            idiomaElegido = false;
        } else {
            this.ingles = "en".equals(usuario.getIdioma());
        }
        ranuraActual = primeraRanuraConPartida();
        guardarUsuario();
        Sonido.aplicar(usuario);
        reemplazar(menu);
    }

    private int primeraRanuraConPartida() {
        if (usuario == null) {
            return 1;
        }
        for (int ranura = 1; ranura <= ArchivosSokoban.MAX_RANURAS; ranura++) {
            if (ArchivosSokoban.existe(GestorUsuarios.carpetaPartida(usuario.getNombreUsuario()), ranura)) {
                return ranura;
            }
        }
        return 1;
    }

    public boolean eliminarCuenta() {
        if (usuario == null) {
            return false;
        }
        String nombre = usuario.getNombreUsuario();
        if (actual != null) {
            actual.liberar();
        }
        Sonido.detenerTodo();
        if (!GestorUsuarios.eliminar(nombre)) {
            return false;
        }
        usuario = null;
        ranuraActual = 1;
        pilaNavegacion.clear();
        login.limpiar();
        mostrarPantalla(login);
        Sonido.setVolumenMusica(0.7);
        Sonido.setVolumenEfectos(0.8);
        Sonido.setMusicaActiva(true);
        Sonido.setEfectosActivos(true);
        Sonido.setSilenciado(false);
        return true;
    }

    public void cerrarSesion() {
        cerrarActual(actual instanceof PantallaJuego);
        actual = null;
        guardarUsuario();
        usuario = null;
        ingles = false;
        ranuraActual = 1;
        pilaNavegacion.clear();
        Sonido.detenerTodo();
        login.limpiar();
        mostrarPantalla(login);
    }

    public void guardarUsuario() {
        if (usuario == null) {
            return;
        }
        try {
            GestorUsuarios.guardar(usuario);
        } catch (IOException e) {
            System.err.println("No se pudo guardar el perfil: " + e.getMessage());
        }
    }

    public void salir() {
        if (actual != null) {
            actual.liberar();
        }
        guardarUsuario();
        Sonido.cerrar();
        dispose();
        System.exit(0);
    }

    private void agregar(Pantalla pantalla) {
        if (pantalla.getParent() == null) {
            quitarTarjeta(pantalla.getNombre());
            contenedor.add(pantalla, pantalla.getNombre());
        }
    }

    private void quitarTarjeta(String nombre) {
        for (java.awt.Component componente : contenedor.getComponents()) {
            if (componente instanceof Pantalla && nombre.equals(((Pantalla) componente).getNombre())) {
                contenedor.remove(componente);
            }
        }
    }

    private void mostrarPantalla(Pantalla pantalla) {
        agregar(pantalla);
        actual = pantalla;
        tarjetas.show(contenedor, pantalla.getNombre());
        pantalla.mostrar();
        if (usuario != null && !(pantalla instanceof PantallaJuego)) {
            Sonido.reproducirMenu();
        }
    }

    private void cerrarActual(boolean eliminar) {
        if (actual == null) {
            return;
        }
        actual.ocultar();
        actual.liberar();
        if (eliminar) {
            contenedor.remove(actual);
        }
    }

    private String t(String espanol, String ingles) {
        return this.ingles ? ingles : espanol;
    }
}
