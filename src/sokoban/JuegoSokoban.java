package sokoban;

import java.io.File;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.SwingUtilities;

public class JuegoSokoban extends Juego {
    public static final int VIDAS_INICIALES = 3;
    public static final int LIMITE_DESHACER = 25;

    private final Object bloqueo = new Object();
    private final File carpetaPartida;
    private final int ranura;
    private final long fechaInicio;
    private final Stack<Movimiento> pilaDeshacer = new Stack<>();
    private final Queue<EventoJuego> eventos = new LinkedList<>();
    private final Queue<Mensaje> mensajes = new LinkedList<>();
    private final List<Runnable> oyentes = new CopyOnWriteArrayList<>();

    private Nivel nivel;
    private int numeroNivel;
    private int nivelDesbloqueado;
    private boolean[] completados;
    private int[] puntajesNivel;
    private int[] estrellasNivel;
    private int movimientos;
    private int empujes;
    private int puntaje;
    private int vidas;
    private int fallos;
    private int fallosNivel;
    private int puntajeNivelActual;
    private long tiempoNivelActual;
    private long tiempoRestante;
    private long tiempoJugado;
    private boolean pausado;
    private volatile boolean ejecutando;
    private boolean victoriaNivel;
    private boolean juegoTerminado;
    private volatile boolean guardarPendiente;
    private Mensaje mensajeActual;
    private long mensajeHasta;
    private int archivosBinarios;

    private HiloLogica hiloLogica;
    private HiloTemporizador hiloTemporizador;
    private HiloGuardado hiloGuardado;

    public JuegoSokoban(File carpetaPartida) {
        this(carpetaPartida, 1, -1, true);
    }

    public JuegoSokoban(File carpetaPartida, int nivelSolicitado) {
        this(carpetaPartida, 1, nivelSolicitado, true);
    }

    public JuegoSokoban(File carpetaPartida, int nivelSolicitado, boolean reanudar) {
        this(carpetaPartida, 1, nivelSolicitado, reanudar);
    }

    public JuegoSokoban(File carpetaPartida, int ranura, int nivelSolicitado) {
        this(carpetaPartida, ranura, nivelSolicitado, true);
    }

    public JuegoSokoban(File carpetaPartida, int ranura, int nivelSolicitado, boolean reanudar) {
        super("Sokoban");
        this.carpetaPartida = carpetaPartida;
        this.ranura = Math.max(1, Math.min(ranura, ArchivosSokoban.MAX_RANURAS));
        Partida guardada = ArchivosSokoban.cargar(carpetaPartida, this.ranura);
        this.completados = new boolean[Niveles.total()];
        this.puntajesNivel = new int[Niveles.total()];
        this.estrellasNivel = new int[Niveles.total()];
        this.numeroNivel = 1;
        this.nivelDesbloqueado = 1;
        this.puntaje = 0;
        this.movimientos = 0;
        this.empujes = 0;
        this.vidas = VIDAS_INICIALES;
        this.fallos = 0;
        this.fallosNivel = 0;
        this.puntajeNivelActual = 0;
        this.tiempoNivelActual = 0;
        this.tiempoJugado = 0;
        this.fechaInicio = guardada != null && guardada.getFechaInicio() > 0
                ? guardada.getFechaInicio() : System.currentTimeMillis();

        if (guardada != null) {
            boolean[] guardadosCompletados = guardada.getCompletados();
            this.completados = new boolean[Niveles.total()];
            System.arraycopy(guardadosCompletados, 0, this.completados, 0,
                    Math.min(guardadosCompletados.length, this.completados.length));
            int[] guardadosPuntajes = guardada.getPuntajesNivel();
            this.puntajesNivel = new int[Niveles.total()];
            System.arraycopy(guardadosPuntajes, 0, this.puntajesNivel, 0,
                    Math.min(guardadosPuntajes.length, this.puntajesNivel.length));
            int[] guardadasEstrellas = guardada.getEstrellasNivel();
            this.estrellasNivel = new int[Niveles.total()];
            System.arraycopy(guardadasEstrellas, 0, this.estrellasNivel, 0,
                    Math.min(guardadasEstrellas.length, this.estrellasNivel.length));
            this.numeroNivel = limitar(guardada.getNivelActual(), 1, Niveles.total());
            this.nivelDesbloqueado = limitar(guardada.getNivelDesbloqueado(), this.numeroNivel, Niveles.total());
            this.puntaje = Math.max(0, guardada.getPuntaje());
            this.movimientos = Math.max(0, guardada.getMovimientos());
            this.empujes = Math.max(0, guardada.getEmpujes());
            this.vidas = guardada.getVidas() > 0 ? limitar(guardada.getVidas(), 1, VIDAS_INICIALES) : VIDAS_INICIALES;
            this.fallos = Math.max(0, guardada.getFallos());
            this.tiempoJugado = Math.max(0, guardada.getTiempoJugado());
        }
        for (int i = 0; i < estrellasNivel.length; i++) {
            if (completados[i] && estrellasNivel[i] <= 0) {
                estrellasNivel[i] = calcularEstrellas(i + 1, puntajesNivel[i]);
            }
        }

        if (nivelSolicitado >= 1 && nivelSolicitado <= nivelDesbloqueado) {
            this.numeroNivel = nivelSolicitado;
            this.movimientos = 0;
            this.empujes = 0;
            this.vidas = VIDAS_INICIALES;
            this.fallos = 0;
            this.fallosNivel = 0;
            this.puntajeNivelActual = 0;
            this.tiempoNivelActual = 0;
        }

        this.nivel = Niveles.crear(this.numeroNivel);
        this.tiempoRestante = this.nivel.getTiempoLimite();
        boolean nivelCompletado = this.completados[this.numeroNivel - 1];
        if (reanudar && guardada != null && this.numeroNivel == guardada.getNivelActual()) {
            if (nivelCompletado) {
                this.movimientos = 0;
                this.empujes = 0;
                this.vidas = VIDAS_INICIALES;
                this.fallos = 0;
                this.fallosNivel = 0;
                this.puntajeNivelActual = 0;
                this.tiempoNivelActual = 0;
            } else {
                this.tiempoRestante = guardada.getTiempoRestante() > 0
                        ? Math.min(guardada.getTiempoRestante(), this.nivel.getTiempoLimite())
                        : this.nivel.getTiempoLimite();
                aplicarPosicionesGuardadas(guardada);
            }
        }
        this.archivosBinarios = ArchivosSokoban.contarArchivosBin(carpetaPartida);
    }

    public int getRanura() {
        return ranura;
    }

    public int getEstrellasNivel(int numero) {
        synchronized (bloqueo) {
            if (numero < 1 || numero > estrellasNivel.length) {
                return 0;
            }
            return estrellasNivel[numero - 1];
        }
    }

    public void addListener(Runnable oyente) {
        oyentes.add(oyente);
    }

    public boolean isNivelCompletado(int numero) {
        synchronized (bloqueo) {
            return numero >= 1 && numero <= Niveles.total() && completados[numero - 1];
        }
    }

    @Override
    public void iniciar() {
        synchronized (bloqueo) {
            if (ejecutando) {
                return;
            }
            ejecutando = true;
            pausado = false;
        }
        hiloLogica = new HiloLogica();
        hiloTemporizador = new HiloTemporizador();
        hiloGuardado = new HiloGuardado();
        hiloLogica.start();
        hiloTemporizador.start();
        hiloGuardado.start();
        encolarMensaje(new Mensaje("Usa las flechas para moverte y Z para deshacer",
                "Use arrow keys to move and Z to undo"));
        notificarCambio();
    }

    @Override
    public void actualizar() {
        notificarCambio();
    }

    @Override
    public String dibujar() {
        synchronized (bloqueo) {
            char[][] celdas = nivel.getCeldas();
            List<Entidad> entidades = nivel.getEntidades();
            StringBuilder resultado = new StringBuilder();
            for (int y = 0; y < nivel.getAlto(); y++) {
                for (int x = 0; x < nivel.getAncho(); x++) {
                    char simbolo = celdas[y][x] == '#' ? '#' : ' ';
                    for (Entidad entidad : entidades) {
                        if (entidad.getX() == x && entidad.getY() == y) {
                            simbolo = entidad.getSimbolo();
                        }
                    }
                    resultado.append(simbolo);
                }
                resultado.append('\n');
            }
            return resultado.toString();
        }
    }

    @Override
    public boolean verificarVictoria() {
        synchronized (bloqueo) {
            return verificarVictoriaInterna();
        }
    }

    @Override
    public void detener() {
        synchronized (bloqueo) {
            if (!ejecutando) {
                return;
            }
            ejecutando = false;
        }
        guardarAhora();
        if (hiloLogica != null) {
            hiloLogica.interrupt();
        }
        if (hiloTemporizador != null) {
            hiloTemporizador.interrupt();
        }
        if (hiloGuardado != null) {
            hiloGuardado.interrupt();
        }
        esperar(hiloLogica);
        esperar(hiloTemporizador);
        esperar(hiloGuardado);
    }

    public void mover(int dx, int dy) {
        encolarEvento(EventoJuego.desdeDireccion(dx, dy));
    }

    public void deshacer() {
        encolarEvento(new EventoJuego(EventoJuego.Tipo.DESHACER));
    }

    public void reiniciar() {
        encolarEvento(new EventoJuego(EventoJuego.Tipo.REINICIAR));
    }

    public void alternarPausa() {
        synchronized (bloqueo) {
            EventoJuego.Tipo tipo = pausado ? EventoJuego.Tipo.CONTINUAR : EventoJuego.Tipo.PAUSA;
            encolarEvento(new EventoJuego(tipo));
        }
    }

    public void forzarTiempo(long segundos) {
        synchronized (bloqueo) {
            if (juegoTerminado || victoriaNivel) {
                return;
            }
            tiempoRestante = Math.max(0, segundos);
            guardarPendiente = true;
        }
        notificarCambio();
    }

    public void siguienteNivel() {
        encolarEvento(new EventoJuego(EventoJuego.Tipo.SIGUIENTE));
    }

    public void guardarAhora() {
        Partida partida;
        synchronized (bloqueo) {
            partida = crearPartida();
        }
        try {
            ArchivosSokoban.guardar(carpetaPartida, ranura, partida);
        } catch (IOException e) {
            synchronized (bloqueo) {
                mensajeActual = new Mensaje("No se pudo guardar la partida", "Could not save the game");
                mensajeHasta = System.currentTimeMillis() + 2500;
            }
        }
        synchronized (bloqueo) {
            archivosBinarios = ArchivosSokoban.contarArchivosBin(carpetaPartida);
        }
        notificarCambio();
    }

    public EstadoJuego getEstado() {
        synchronized (bloqueo) {
            boolean[][] visitado = new boolean[nivel.getAlto()][nivel.getAncho()];
            Jugador jugador = nivel.getJugador();
            int alcanzables = jugador == null ? 0 : contarCasillasAlcanzables(jugador.getX(), jugador.getY(), visitado);
            return new EstadoJuego(
                    nivel.getNumero(),
                    nivel.getNombre(false),
                    nivel.getNombre(true),
                    movimientos,
                    empujes,
                    nivel.getLimiteMovimientos(),
                    puntaje,
                    vidas,
                    fallos,
                    puntajeNivelActual,
                    tiempoNivelActual,
                    fallosNivel,
                    tiempoRestante,
                    tiempoJugado,
                    pausado,
                    victoriaNivel,
                    juegoTerminado,
                    archivosBinarios,
                    alcanzables,
                    nivel.contarCajasEnObjetivo(),
                    nivel.getCajas().size(),
                    nivel.getCeldas(),
                    nivel.getEntidades(),
                    mensajeActual
            );
        }
    }

    private void encolarEvento(EventoJuego evento) {
        synchronized (eventos) {
            eventos.add(evento);
        }
    }

    private EventoJuego siguienteEvento() {
        synchronized (eventos) {
            return eventos.poll();
        }
    }

    private void encolarMensaje(Mensaje mensaje) {
        synchronized (mensajes) {
            mensajes.add(mensaje);
        }
    }

    private Mensaje siguienteMensaje() {
        synchronized (mensajes) {
            return mensajes.poll();
        }
    }

    private void procesarEvento(EventoJuego evento) {
        synchronized (bloqueo) {
            switch (evento.getTipo()) {
                case PAUSA:
                    if (!juegoTerminado && !victoriaNivel) {
                        pausado = true;
                    }
                    break;
                case CONTINUAR:
                    if (!juegoTerminado && !victoriaNivel) {
                        pausado = false;
                    }
                    break;
                case REINICIAR:
                    if (juegoTerminado) {
                        vidas = VIDAS_INICIALES;
                        fallos = 0;
                    }
                    reiniciarNivelInterno(true);
                    break;
                case SIGUIENTE:
                    irSiguienteNivelInterno();
                    break;
                case DESHACER:
                    if (!pausado && !juegoTerminado && !victoriaNivel) {
                        deshacerInterno();
                    }
                    break;
                case ARRIBA:
                    if (!pausado && !juegoTerminado && !victoriaNivel) {
                        moverInterno(0, -1);
                    }
                    break;
                case ABAJO:
                    if (!pausado && !juegoTerminado && !victoriaNivel) {
                        moverInterno(0, 1);
                    }
                    break;
                case IZQUIERDA:
                    if (!pausado && !juegoTerminado && !victoriaNivel) {
                        moverInterno(-1, 0);
                    }
                    break;
                case DERECHA:
                    if (!pausado && !juegoTerminado && !victoriaNivel) {
                        moverInterno(1, 0);
                    }
                    break;
                default:
                    break;
            }
        }
        notificarCambio();
    }

    private void moverInterno(int dx, int dy) {
        Jugador jugador = nivel.getJugador();
        if (jugador == null) {
            return;
        }
        int nx = jugador.getX() + dx;
        int ny = jugador.getY() + dy;
        if (nivel.esPared(nx, ny)) {
            encolarMensaje(new Mensaje("No puedes atravesar una pared", "You cannot walk through a wall"));
            return;
        }

        Caja caja = nivel.getCaja(nx, ny);
        if (caja != null) {
            int cx = caja.getX() + dx;
            int cy = caja.getY() + dy;
            if (nivel.esPared(cx, cy) || nivel.getCaja(cx, cy) != null) {
                encolarMensaje(new Mensaje("La caja no puede empujarse", "The box cannot be pushed"));
                return;
            }
        }

        Movimiento movimiento = new Movimiento(jugador.getX(), jugador.getY(), caja,
                caja == null ? 0 : caja.getX(), caja == null ? 0 : caja.getY(),
                movimientos, empujes, puntaje);

        if (caja != null) {
            caja.setPosicion(caja.getX() + dx, caja.getY() + dy);
            empujes++;
        }
        jugador.setPosicion(nx, ny);
        movimientos++;
        puntaje++;
        pilaDeshacer.push(movimiento);
        if (pilaDeshacer.size() > LIMITE_DESHACER) {
            pilaDeshacer.remove(0);
        }

        if (verificarVictoriaInterna()) {
            completarNivelInterno();
        } else {
            if (caja != null
                    && !cajaPuedeLlegarAObjetivo(caja.getX(), caja.getY(),
                    new boolean[nivel.getAlto()][nivel.getAncho()])) {
                encolarMensaje(new Mensaje("Caja bloqueada, usa deshacer", "Blocked box, use undo"));
            }
            if (nivel.getLimiteMovimientos() > 0 && movimientos > nivel.getLimiteMovimientos()) {
                registrarFallo(new Mensaje("Superaste el límite de movimientos", "Move limit exceeded"));
            }
        }
        guardarPendiente = true;
    }

    private void deshacerInterno() {
        if (pilaDeshacer.empty()) {
            encolarMensaje(new Mensaje("No hay movimientos para deshacer", "There are no moves to undo"));
            return;
        }
        Movimiento movimiento = pilaDeshacer.pop();
        if (nivel.getJugador() == null) {
            return;
        }
        nivel.getJugador().setPosicion(movimiento.getJugadorX(), movimiento.getJugadorY());
        if (movimiento.isEmpujado()) {
            movimiento.getCaja().setPosicion(movimiento.getCajaX(), movimiento.getCajaY());
        }
        movimientos = movimiento.getMovimientos();
        empujes = movimiento.getEmpujes();
        puntaje = movimiento.getPuntaje();
        victoriaNivel = false;
        encolarMensaje(new Mensaje("Movimiento deshecho", "Move undone"));
        guardarPendiente = true;
    }

    private void reiniciarNivelInterno(boolean avisar) {
        nivel = Niveles.crear(numeroNivel);
        pilaDeshacer.clear();
        movimientos = 0;
        empujes = 0;
        puntajeNivelActual = 0;
        tiempoNivelActual = 0;
        tiempoRestante = nivel.getTiempoLimite();
        victoriaNivel = false;
        juegoTerminado = false;
        pausado = false;
        guardarPendiente = true;
        if (avisar) {
            encolarMensaje(new Mensaje("Nivel reiniciado", "Level restarted"));
        }
    }

    private void irSiguienteNivelInterno() {
        if (!victoriaNivel || numeroNivel >= Niveles.total()) {
            return;
        }
        numeroNivel++;
        nivel = Niveles.crear(numeroNivel);
        pilaDeshacer.clear();
        movimientos = 0;
        empujes = 0;
        fallosNivel = 0;
        puntajeNivelActual = 0;
        tiempoNivelActual = 0;
        tiempoRestante = nivel.getTiempoLimite();
        victoriaNivel = false;
        juegoTerminado = false;
        pausado = false;
        guardarPendiente = true;
        encolarMensaje(new Mensaje("Nivel " + numeroNivel + " iniciado", "Level " + numeroNivel + " started"));
    }

    private void registrarFallo(Mensaje motivo) {
        vidas--;
        fallos++;
        fallosNivel++;
        if (vidas <= 0) {
            vidas = 0;
            juegoTerminado = true;
            pausado = true;
            encolarMensaje(new Mensaje("Sin vidas. Pulsa reiniciar para intentar de nuevo.",
                    "No lives left. Press restart to try again."));
        } else {
            reiniciarNivelInterno(false);
            encolarMensaje(motivo);
        }
        guardarPendiente = true;
    }

    private void completarNivelInterno() {
        victoriaNivel = true;
        pausado = true;
        completados[numeroNivel - 1] = true;
        if (numeroNivel < Niveles.total() && numeroNivel + 1 > nivelDesbloqueado) {
            nivelDesbloqueado = numeroNivel + 1;
        }
        int bonificacion = nivel.getPuntajeBase() + (int) (tiempoRestante * 2) - movimientos;
        int puntajeNivel = Math.max(bonificacion, 10);
        puntajeNivelActual = puntajeNivel;
        if (puntajeNivel > puntajesNivel[numeroNivel - 1]) {
            puntajesNivel[numeroNivel - 1] = puntajeNivel;
        }
        int estrellas = calcularEstrellas(numeroNivel, puntajeNivel);
        if (estrellas > estrellasNivel[numeroNivel - 1]) {
            estrellasNivel[numeroNivel - 1] = estrellas;
        }
        puntaje += puntajeNivel;
        if (numeroNivel == Niveles.total()) {
            juegoTerminado = true;
            encolarMensaje(new Mensaje("Juego completado! Puntaje final: " + puntaje,
                    "Game completed! Final score: " + puntaje));
        } else {
            encolarMensaje(new Mensaje("Nivel superado. Pulsa siguiente nivel.",
                    "Level cleared. Press next level."));
        }
        guardarPendiente = true;
    }

    private boolean verificarVictoriaInterna() {
        return nivel.todasLasCajasEnObjetivo();
    }

    private int contarCasillasAlcanzables(int x, int y, boolean[][] visitado) {
        if (x < 0 || y < 0 || y >= visitado.length || x >= visitado[0].length) {
            return 0;
        }
        if (visitado[y][x] || nivel.esPared(x, y) || nivel.getCaja(x, y) != null) {
            return 0;
        }
        visitado[y][x] = true;
        return 1
                + contarCasillasAlcanzables(x, y - 1, visitado)
                + contarCasillasAlcanzables(x, y + 1, visitado)
                + contarCasillasAlcanzables(x - 1, y, visitado)
                + contarCasillasAlcanzables(x + 1, y, visitado);
    }

    private boolean cajaPuedeLlegarAObjetivo(int x, int y, boolean[][] visitado) {
        if (x < 0 || y < 0 || y >= visitado.length || x >= visitado[0].length) {
            return false;
        }
        if (visitado[y][x] || nivel.esPared(x, y)) {
            return false;
        }
        visitado[y][x] = true;
        if (nivel.esObjetivo(x, y)) {
            return true;
        }
        int[][] direcciones = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] direccion : direcciones) {
            int nx = x + direccion[0];
            int ny = y + direccion[1];
            if (nivel.esPared(nx, ny) || nivel.getCaja(nx, ny) != null) {
                continue;
            }
            if (cajaPuedeLlegarAObjetivo(nx, ny, visitado)) {
                return true;
            }
        }
        return false;
    }

    private int calcularEstrellas(int numero, int puntaje) {
        Nivel referencia = Niveles.crear(numero);
        int base = Math.max(1, referencia.getPuntajeBase());
        if (puntaje >= base * 2) {
            return 3;
        }
        if (puntaje >= base + base / 2) {
            return 2;
        }
        return 1;
    }

    private Partida crearPartida() {
        Partida partida = new Partida();
        partida.setNivelActual(numeroNivel);
        partida.setNivelDesbloqueado(Math.max(nivelDesbloqueado, numeroNivel));
        partida.setCompletados(completados);
        partida.setPuntajesNivel(puntajesNivel);
        partida.setEstrellasNivel(estrellasNivel);
        partida.setFechaInicio(fechaInicio);
        partida.setFechaGuardado(System.currentTimeMillis());
        partida.setNombreRanura("Ranura " + ranura);
        partida.setMovimientos(movimientos);
        partida.setEmpujes(empujes);
        partida.setPuntaje(puntaje);
        partida.setVidas(vidas);
        partida.setFallos(fallos);
        partida.setTiempoRestante(tiempoRestante);
        partida.setTiempoJugado(tiempoJugado);
        Jugador jugador = nivel.getJugador();
        if (jugador != null) {
            partida.setJugadorX(jugador.getX());
            partida.setJugadorY(jugador.getY());
        }
        List<Caja> cajas = nivel.getCajas();
        int[][] posiciones = new int[cajas.size()][2];
        for (int i = 0; i < cajas.size(); i++) {
            posiciones[i][0] = cajas.get(i).getX();
            posiciones[i][1] = cajas.get(i).getY();
        }
        partida.setCajas(posiciones);
        return partida;
    }

    private void aplicarPosicionesGuardadas(Partida guardada) {
        List<Caja> cajas = nivel.getCajas();
        int[][] posiciones = guardada.getCajas();
        boolean[][] ocupado = new boolean[nivel.getAlto()][nivel.getAncho()];
        boolean valido = posiciones.length == cajas.size();
        if (valido) {
            for (int i = 0; i < posiciones.length; i++) {
                if (posiciones[i] == null || posiciones[i].length < 2) {
                    valido = false;
                    break;
                }
                int x = posiciones[i][0];
                int y = posiciones[i][1];
                if (nivel.esPared(x, y) || x < 0 || y < 0 || x >= nivel.getAncho() || y >= nivel.getAlto()
                        || ocupado[y][x]) {
                    valido = false;
                    break;
                }
                ocupado[y][x] = true;
            }
        }
        if (valido) {
            for (int i = 0; i < cajas.size(); i++) {
                cajas.get(i).setPosicion(posiciones[i][0], posiciones[i][1]);
            }
        }
        if (nivel.getJugador() == null) {
            return;
        }
        int px = guardada.getJugadorX();
        int py = guardada.getJugadorY();
        if (!nivel.esPared(px, py) && px >= 0 && py >= 0 && px < nivel.getAncho() && py < nivel.getAlto()
                && !ocupado[py][px]) {
            nivel.getJugador().setPosicion(px, py);
        }
    }

    private void notificarCambio() {
        for (Runnable oyente : oyentes) {
            SwingUtilities.invokeLater(oyente);
        }
    }

    private void esperar(Thread hilo) {
        if (hilo == null) {
            return;
        }
        try {
            hilo.join(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private int limitar(int valor, int minimo, int maximo) {
        return Math.max(minimo, Math.min(valor, maximo));
    }

    private class HiloLogica extends Thread {
        HiloLogica() {
            super("sokoban-logica");
            setDaemon(true);
        }

        @Override
        public void run() {
            while (ejecutando) {
                EventoJuego evento = siguienteEvento();
                if (evento != null) {
                    procesarEvento(evento);
                }
                synchronized (bloqueo) {
                    if (mensajeActual == null || System.currentTimeMillis() >= mensajeHasta) {
                        Mensaje mensaje = siguienteMensaje();
                        if (mensaje != null) {
                            mensajeActual = mensaje;
                            mensajeHasta = System.currentTimeMillis() + 2500;
                            notificarCambio();
                        } else {
                            mensajeActual = null;
                        }
                    }
                }
                try {
                    Thread.sleep(25);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }

    private class HiloTemporizador extends Thread {
        HiloTemporizador() {
            super("sokoban-temporizador");
            setDaemon(true);
        }

        @Override
        public void run() {
            while (ejecutando) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
                synchronized (bloqueo) {
                    if (!ejecutando) {
                        break;
                    }
                    if (!pausado && !victoriaNivel && !juegoTerminado && tiempoRestante > 0) {
                        tiempoRestante--;
                        tiempoJugado++;
                        tiempoNivelActual++;
                        if (tiempoRestante == 0) {
                            vidas--;
                            fallos++;
                            fallosNivel++;
                            if (vidas <= 0) {
                                vidas = 0;
                                juegoTerminado = true;
                                pausado = true;
                                encolarMensaje(new Mensaje("Se agotó el tiempo. Pulsa reiniciar.",
                                        "Time ran out. Press restart."));
                            } else {
                                reiniciarNivelInterno(false);
                                encolarMensaje(new Mensaje("Se agotó el tiempo", "Time ran out"));
                            }
                            guardarPendiente = true;
                        }
                    }
                }
                notificarCambio();
            }
        }
    }

    private class HiloGuardado extends Thread {
        HiloGuardado() {
            super("sokoban-guardado");
            setDaemon(true);
        }

        @Override
        public void run() {
            while (ejecutando) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    break;
                }
                if (guardarPendiente) {
                    guardarPendiente = false;
                    guardarAhora();
                }
            }
        }
    }
}
