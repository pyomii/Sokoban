package sokoban;

import java.util.ArrayList;
import java.util.List;

public abstract class Nivel {
    private final int numero;
    private final String nombre;
    private final String nombreIngles;
    private final char[][] celdas;
    private final int ancho;
    private final int alto;
    private final int limiteMovimientos;
    private final int tiempoLimite;
    private final int puntajeBase;
    private final Jugador jugador;
    private final List<Caja> cajas;
    private final List<Objetivo> objetivos;
    private final List<Pared> paredes;

    protected Nivel(int numero, String nombre, String nombreIngles, String[] filas,
                    int limiteMovimientos, int tiempoLimite, int puntajeBase) {
        this.numero = numero;
        this.nombre = nombre;
        this.nombreIngles = nombreIngles;
        this.limiteMovimientos = limiteMovimientos;
        this.tiempoLimite = tiempoLimite;
        this.puntajeBase = puntajeBase;
        this.cajas = new ArrayList<>();
        this.objetivos = new ArrayList<>();
        this.paredes = new ArrayList<>();

        int filasTotales = filas.length;
        int columnasTotales = 0;
        for (String fila : filas) {
            columnasTotales = Math.max(columnasTotales, fila.length());
        }
        this.alto = filasTotales;
        this.ancho = columnasTotales;
        this.celdas = new char[alto][ancho];

        Jugador jugadorTemporal = null;
        for (int y = 0; y < alto; y++) {
            String fila = filas[y];
            for (int x = 0; x < ancho; x++) {
                char simbolo = x < fila.length() ? fila.charAt(x) : '#';
                if (simbolo == '#') {
                    celdas[y][x] = '#';
                    paredes.add(new Pared(x, y));
                } else if (simbolo == '.') {
                    celdas[y][x] = '.';
                    objetivos.add(new Objetivo(x, y));
                } else if (simbolo == '$') {
                    celdas[y][x] = ' ';
                    cajas.add(new Caja(x, y));
                } else if (simbolo == '@') {
                    celdas[y][x] = ' ';
                    jugadorTemporal = new Jugador(x, y);
                } else if (simbolo == '*') {
                    celdas[y][x] = '.';
                    objetivos.add(new Objetivo(x, y));
                    cajas.add(new Caja(x, y));
                } else if (simbolo == '+') {
                    celdas[y][x] = '.';
                    objetivos.add(new Objetivo(x, y));
                    jugadorTemporal = new Jugador(x, y);
                } else {
                    celdas[y][x] = ' ';
                }
            }
        }
        this.jugador = jugadorTemporal;
    }

    public int getNumero() {
        return numero;
    }

    public String getNombre(boolean ingles) {
        return ingles ? nombreIngles : nombre;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public int getLimiteMovimientos() {
        return limiteMovimientos;
    }

    public int getTiempoLimite() {
        return tiempoLimite;
    }

    public int getPuntajeBase() {
        return puntajeBase;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public List<Caja> getCajas() {
        return cajas;
    }

    public List<Objetivo> getObjetivos() {
        return objetivos;
    }

    public char[][] getCeldas() {
        char[][] copia = new char[alto][ancho];
        for (int y = 0; y < alto; y++) {
            System.arraycopy(celdas[y], 0, copia[y], 0, ancho);
        }
        return copia;
    }

    public List<Entidad> getEntidades() {
        List<Entidad> lista = new ArrayList<>();
        lista.addAll(paredes);
        lista.addAll(objetivos);
        lista.addAll(cajas);
        if (jugador != null) {
            lista.add(jugador);
        }
        return lista;
    }

    public boolean esPared(int x, int y) {
        if (x < 0 || y < 0 || x >= ancho || y >= alto) {
            return true;
        }
        return celdas[y][x] == '#';
    }

    public boolean esObjetivo(int x, int y) {
        if (x < 0 || y < 0 || x >= ancho || y >= alto) {
            return false;
        }
        return celdas[y][x] == '.';
    }

    public Caja getCaja(int x, int y) {
        for (Caja caja : cajas) {
            if (caja.getX() == x && caja.getY() == y) {
                return caja;
            }
        }
        return null;
    }

    public int contarCajasEnObjetivo() {
        int total = 0;
        for (Caja caja : cajas) {
            if (esObjetivo(caja.getX(), caja.getY())) {
                total++;
            }
        }
        return total;
    }

    public boolean todasLasCajasEnObjetivo() {
        return !cajas.isEmpty() && contarCajasEnObjetivo() == cajas.size();
    }
}
