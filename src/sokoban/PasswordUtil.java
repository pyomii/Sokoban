package sokoban;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String generarSal() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    public static String hash(String contrasena, String sal) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] resultado = digest.digest((sal + contrasena).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(resultado);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean verificar(String contrasena, String sal, String hashGuardado) {
        return hash(contrasena, sal).equals(hashGuardado);
    }

    public static boolean esContrasenaValida(String contrasena) {
        if (contrasena == null || contrasena.length() < 8) {
            return false;
        }
        boolean mayuscula = false;
        boolean minuscula = false;
        boolean numero = false;
        boolean simbolo = false;
        for (char c : contrasena.toCharArray()) {
            if (Character.isUpperCase(c)) {
                mayuscula = true;
            } else if (Character.isLowerCase(c)) {
                minuscula = true;
            } else if (Character.isDigit(c)) {
                numero = true;
            } else {
                simbolo = true;
            }
        }
        return mayuscula && minuscula && numero && simbolo;
    }

    public static boolean esUsuarioValido(String usuario) {
        return usuario != null && usuario.matches("[A-Za-z0-9_]{3,20}");
    }
}
