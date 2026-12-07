package sokoban;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

public final class RecursosVisuales {
    private static final File BASE = new File("src/img");
    private static final String RECURSO_BASE = "/img/";
    private static final String[] EXTENSIONES = {".png", ".jpg", ".jpeg", ".gif"};
    private static final Map<String, ImageIcon> CACHE = new HashMap<>();
    private static final Map<String, BufferedImage> CACHE_SIN_FONDO = new HashMap<>();
    private static final Map<String, File> POR_NOMBRE = new HashMap<>();
    private static final Map<String, File> POR_RAIZ = new HashMap<>();
    private static final Map<String, URL> RECURSOS = new HashMap<>();
    private static boolean indexado;

    private RecursosVisuales() {
    }

    public static ImageIcon icono(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            return null;
        }
        String clave = "icono:" + normalizar(ruta);
        if (CACHE.containsKey(clave)) {
            return CACHE.get(clave);
        }
        ImageIcon icono = null;
        File archivo = archivo(ruta);
        if (archivo != null) {
            icono = new ImageIcon(archivo.getAbsolutePath());
        } else {
            URL recurso = recurso(ruta);
            if (recurso != null) {
                icono = new ImageIcon(recurso);
            }
        }
        CACHE.put(clave, icono);
        return icono;
    }

    public static ImageIcon iconoEscalado(String ruta, int ancho, int alto) {
        ImageIcon icono = icono(ruta);
        if (icono == null || ancho <= 0 || alto <= 0) {
            return null;
        }
        String clave = "escala:" + normalizar(ruta) + "#" + ancho + "x" + alto;
        if (CACHE.containsKey(clave)) {
            return CACHE.get(clave);
        }
        Image imagen = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        ImageIcon escalado = new ImageIcon(imagen);
        CACHE.put(clave, escalado);
        return escalado;
    }

    public static BufferedImage imagenSinFondo(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            return null;
        }
        String clave = normalizar(ruta);
        if (CACHE_SIN_FONDO.containsKey(clave)) {
            return CACHE_SIN_FONDO.get(clave);
        }
        ImageIcon base = icono(ruta);
        BufferedImage resultado = base == null ? null : quitarFondoBlanco(aBufferedImage(base.getImage()));
        CACHE_SIN_FONDO.put(clave, resultado);
        return resultado;
    }

    public static ImageIcon iconoSinFondo(String ruta, int ancho, int alto) {
        if (ruta == null || ruta.trim().isEmpty() || ancho <= 0 || alto <= 0) {
            return null;
        }
        String clave = "sinfondo:" + normalizar(ruta) + "#" + ancho + "x" + alto;
        if (CACHE.containsKey(clave)) {
            return CACHE.get(clave);
        }
        BufferedImage imagen = imagenSinFondo(ruta);
        if (imagen == null) {
            CACHE.put(clave, null);
            return null;
        }
        BufferedImage lienzo = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = lienzo.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double escala = Math.min((double) ancho / imagen.getWidth(), (double) alto / imagen.getHeight());
        int anchoFinal = Math.max(1, (int) Math.round(imagen.getWidth() * escala));
        int altoFinal = Math.max(1, (int) Math.round(imagen.getHeight() * escala));
        g2.drawImage(imagen, (ancho - anchoFinal) / 2, (alto - altoFinal) / 2, anchoFinal, altoFinal, null);
        g2.dispose();
        ImageIcon resultado = new ImageIcon(lienzo);
        CACHE.put(clave, resultado);
        return resultado;
    }

    public static void pintarFondo(Graphics2D g2, Image imagen, int ancho, int alto) {
        if (imagen == null || ancho <= 0 || alto <= 0) {
            return;
        }
        int anchoImagen = imagen.getWidth(null);
        int altoImagen = imagen.getHeight(null);
        if (anchoImagen <= 0 || altoImagen <= 0) {
            return;
        }
        double escala = Math.min((double) ancho / anchoImagen, (double) alto / altoImagen);
        int dibujoAncho = Math.max(1, (int) Math.ceil(anchoImagen * escala));
        int dibujoAlto = Math.max(1, (int) Math.ceil(altoImagen * escala));
        int offsetX = (ancho - dibujoAncho) / 2;
        int offsetY = (alto - dibujoAlto) / 2;
        if (offsetX > 0) {
            Graphics2D izquierda = (Graphics2D) g2.create();
            izquierda.translate(offsetX, offsetY);
            izquierda.scale(-1, 1);
            izquierda.drawImage(imagen, 0, 0, dibujoAncho, dibujoAlto, null);
            izquierda.dispose();
            Graphics2D derecha = (Graphics2D) g2.create();
            derecha.translate(offsetX + dibujoAncho, offsetY);
            derecha.scale(-1, 1);
            derecha.drawImage(imagen, -dibujoAncho, 0, dibujoAncho, dibujoAlto, null);
            derecha.dispose();
        } else if (offsetY > 0) {
            Graphics2D arriba = (Graphics2D) g2.create();
            arriba.translate(offsetX, offsetY);
            arriba.scale(1, -1);
            arriba.drawImage(imagen, 0, 0, dibujoAncho, dibujoAlto, null);
            arriba.dispose();
            Graphics2D abajo = (Graphics2D) g2.create();
            abajo.translate(offsetX, offsetY + dibujoAlto);
            abajo.scale(1, -1);
            abajo.drawImage(imagen, 0, -dibujoAlto, dibujoAncho, dibujoAlto, null);
            abajo.dispose();
        }
        g2.drawImage(imagen, offsetX, offsetY, dibujoAncho, dibujoAlto, null);
    }

    public static File archivo(String ruta) {
        asegurarIndice();
        String limpia = normalizar(ruta);
        if (limpia.isEmpty()) {
            return null;
        }
        File directo = new File(BASE, limpia);
        if (directo.isFile()) {
            return directo;
        }
        String nombre = new File(limpia).getName().toLowerCase();
        File exacto = POR_NOMBRE.get(nombre);
        if (exacto != null) {
            return exacto;
        }
        return POR_RAIZ.get(sinExtension(nombre));
    }

    public static URL recurso(String ruta) {
        String limpia = normalizar(ruta);
        if (limpia.isEmpty()) {
            return null;
        }
        String clave = limpia.toLowerCase();
        if (RECURSOS.containsKey(clave)) {
            return RECURSOS.get(clave);
        }
        URL url = buscarRecurso(limpia);
        RECURSOS.put(clave, url);
        return url;
    }

    private static URL buscarRecurso(String ruta) {
        URL url = RecursosVisuales.class.getResource(RECURSO_BASE + ruta);
        if (url != null) {
            return url;
        }
        String nombre = new File(ruta).getName();
        url = RecursosVisuales.class.getResource(RECURSO_BASE + nombre);
        if (url != null) {
            return url;
        }
        String raiz = sinExtension(nombre);
        for (String extension : EXTENSIONES) {
            url = RecursosVisuales.class.getResource(RECURSO_BASE + raiz + extension);
            if (url != null) {
                return url;
            }
        }
        return null;
    }

    private static String normalizar(String ruta) {
        String limpia = ruta.trim().replace('\\', '/');
        while (limpia.startsWith("./")) {
            limpia = limpia.substring(2);
        }
        if (limpia.startsWith("/")) {
            limpia = limpia.substring(1);
        }
        if (limpia.startsWith("img/")) {
            limpia = limpia.substring(4);
        }
        return limpia;
    }

    private static String sinExtension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        return punto > 0 ? nombre.substring(0, punto) : nombre;
    }

    private static void asegurarIndice() {
        if (indexado) {
            return;
        }
        indexado = true;
        indexar(BASE);
    }

    private static void indexar(File ruta) {
        if (ruta == null || !ruta.exists()) {
            return;
        }
        if (ruta.isFile()) {
            String nombre = ruta.getName().toLowerCase();
            POR_NOMBRE.putIfAbsent(nombre, ruta);
            String raiz = sinExtension(nombre);
            File previo = POR_RAIZ.get(raiz);
            if (previo == null || prioridad(nombre) < prioridad(previo.getName().toLowerCase())) {
                POR_RAIZ.put(raiz, ruta);
            }
            return;
        }
        File[] hijos = ruta.listFiles();
        if (hijos == null) {
            return;
        }
        for (File hijo : hijos) {
            indexar(hijo);
        }
    }

    private static int prioridad(String nombre) {
        for (int i = 0; i < EXTENSIONES.length; i++) {
            if (nombre.endsWith(EXTENSIONES[i])) {
                return i;
            }
        }
        return EXTENSIONES.length;
    }

    private static BufferedImage aBufferedImage(Image imagen) {
        if (imagen instanceof BufferedImage) {
            return (BufferedImage) imagen;
        }
        int ancho = Math.max(1, imagen.getWidth(null));
        int alto = Math.max(1, imagen.getHeight(null));
        BufferedImage copia = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = copia.createGraphics();
        g2.drawImage(imagen, 0, 0, null);
        g2.dispose();
        return copia;
    }

    private static BufferedImage quitarFondoBlanco(BufferedImage origen) {
        int ancho = origen.getWidth();
        int alto = origen.getHeight();
        BufferedImage salida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = salida.createGraphics();
        g2.drawImage(origen, 0, 0, null);
        g2.dispose();
        boolean[] fondo = new boolean[ancho * alto];
        ArrayDeque<Integer> cola = new ArrayDeque<>();
        for (int x = 0; x < ancho; x++) {
            marcarFondo(origen, fondo, cola, x, 0);
            marcarFondo(origen, fondo, cola, x, alto - 1);
        }
        for (int y = 0; y < alto; y++) {
            marcarFondo(origen, fondo, cola, 0, y);
            marcarFondo(origen, fondo, cola, ancho - 1, y);
        }
        while (!cola.isEmpty()) {
            int indice = cola.poll();
            int x = indice % ancho;
            int y = indice / ancho;
            if (x > 0) {
                marcarFondo(origen, fondo, cola, x - 1, y);
            }
            if (x < ancho - 1) {
                marcarFondo(origen, fondo, cola, x + 1, y);
            }
            if (y > 0) {
                marcarFondo(origen, fondo, cola, x, y - 1);
            }
            if (y < alto - 1) {
                marcarFondo(origen, fondo, cola, x, y + 1);
            }
        }
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int indice = y * ancho + x;
                int argb = salida.getRGB(x, y);
                if (fondo[indice]) {
                    salida.setRGB(x, y, 0);
                    continue;
                }
                int alfa = (argb >>> 24) & 0xff;
                if (alfa == 0) {
                    continue;
                }
                int rojo = (argb >> 16) & 0xff;
                int verde = (argb >> 8) & 0xff;
                int azul = argb & 0xff;
                int minimo = Math.min(rojo, Math.min(verde, azul));
                boolean borde = (x > 0 && fondo[indice - 1]) || (x < ancho - 1 && fondo[indice + 1])
                        || (y > 0 && fondo[indice - ancho]) || (y < alto - 1 && fondo[indice + ancho]);
                if (borde && minimo >= 205) {
                    int nuevoAlfa = Math.max(0, Math.min(alfa, (240 - minimo) * 255 / 35));
                    salida.setRGB(x, y, (nuevoAlfa << 24) | (argb & 0x00ffffff));
                }
            }
        }
        return salida;
    }

    private static void marcarFondo(BufferedImage origen, boolean[] fondo, ArrayDeque<Integer> cola,
            int x, int y) {
        int ancho = origen.getWidth();
        int indice = y * ancho + x;
        if (fondo[indice]) {
            return;
        }
        int argb = origen.getRGB(x, y);
        int rojo = (argb >> 16) & 0xff;
        int verde = (argb >> 8) & 0xff;
        int azul = argb & 0xff;
        if (rojo >= 232 && verde >= 232 && azul >= 232) {
            fondo[indice] = true;
            cola.add(indice);
        }
    }
}
