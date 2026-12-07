package sokoban;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class GestorUsuarios {
    private static final File BASE = new File("datos/usuarios");
    private static final String PERFIL = "perfil.bin";
    private static final String PERFIL_RESPALDO = PERFIL + ".bak";
    private static final String PERFIL_TEMPORAL = PERFIL + ".tmp";

    private GestorUsuarios() {
    }

    public static File carpeta(String nombreUsuario) {
        return new File(BASE, nombreUsuario);
    }

    public static File carpetaPartida(String nombreUsuario) {
        return new File(carpeta(nombreUsuario), "partidas");
    }

    public static boolean existe(String nombreUsuario) {
        File carpeta = carpeta(nombreUsuario);
        return new File(carpeta, PERFIL).exists() || new File(carpeta, PERFIL_RESPALDO).exists();
    }

    public static boolean eliminar(String nombreUsuario) {
        File carpeta = carpeta(nombreUsuario);
        if (!carpeta.exists()) {
            return false;
        }
        return borrar(carpeta);
    }

    private static boolean borrar(File ruta) {
        if (ruta == null || !ruta.exists()) {
            return true;
        }
        File[] hijos = ruta.listFiles();
        if (hijos != null) {
            for (File hijo : hijos) {
                if (!borrar(hijo)) {
                    return false;
                }
            }
        }
        return ruta.delete();
    }

    public static Usuario registrar(String nombreUsuario, String nombreCompleto, String contrasena)
            throws IOException {
        if (existe(nombreUsuario)) {
            throw new IllegalArgumentException("El usuario ya existe");
        }
        String sal = PasswordUtil.generarSal();
        String hash = PasswordUtil.hash(contrasena, sal);
        Usuario usuario = new Usuario(nombreUsuario, nombreCompleto, hash, sal);
        carpeta(nombreUsuario).mkdirs();
        carpetaPartida(nombreUsuario).mkdirs();
        guardar(usuario);
        return usuario;
    }

    public static Usuario autenticar(String nombreUsuario, String contrasena) {
        Usuario usuario = cargar(nombreUsuario);
        if (usuario == null) {
            return null;
        }
        if (PasswordUtil.verificar(contrasena, usuario.getSal(), usuario.getHashContrasena())) {
            return usuario;
        }
        return null;
    }

    public static void guardar(Usuario usuario) throws IOException {
        File carpeta = carpeta(usuario.getNombreUsuario());
        carpeta.mkdirs();
        File archivo = new File(carpeta, PERFIL);
        File temporal = new File(carpeta, PERFIL_TEMPORAL);
        File respaldo = new File(carpeta, PERFIL_RESPALDO);
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(temporal))) {
            salida.writeObject(usuario);
        }
        if (archivo.exists()) {
            Files.copy(archivo.toPath(), respaldo.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            Files.move(temporal.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static Usuario cargar(String nombreUsuario) {
        Usuario usuario = leerPerfil(new File(carpeta(nombreUsuario), PERFIL));
        if (usuario == null) {
            usuario = leerPerfil(new File(carpeta(nombreUsuario), PERFIL_RESPALDO));
        }
        return usuario;
    }

    public static List<Usuario> listarOrdenadosPorPuntaje() {
        ArchivosSokoban.limpiarTemporales(BASE);
        List<Usuario> usuarios = new ArrayList<>();
        recorrer(BASE, usuarios);
        Collections.sort(usuarios, Comparator.comparingInt(Usuario::getPuntajeGeneral).reversed());
        return usuarios;
    }

    private static void recorrer(File ruta, List<Usuario> usuarios) {
        if (ruta == null || !ruta.exists()) {
            return;
        }
        if (ruta.isFile()) {
            if (ruta.getName().equals(PERFIL)) {
                Usuario usuario = leerPerfil(ruta);
                if (usuario != null) {
                    usuarios.add(usuario);
                }
            }
            return;
        }
        File[] hijos = ruta.listFiles();
        if (hijos == null) {
            return;
        }
        for (File hijo : hijos) {
            recorrer(hijo, usuarios);
        }
    }

    private static Usuario leerPerfil(File archivo) {
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            Object objeto = entrada.readObject();
            if (objeto instanceof Usuario) {
                return (Usuario) objeto;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
