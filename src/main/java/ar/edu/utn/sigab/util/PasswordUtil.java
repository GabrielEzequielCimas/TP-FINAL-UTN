package ar.edu.utn.sigab.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * hash de contraseñas con BCrypt, en la base nunca se guarda la contraseña, solo el hash
 *
 * para generar el hash de una clave nueva:
 *   mvn -q compile exec:java -Dexec.mainClass=ar.edu.utn.sigab.util.PasswordUtil -Dexec.args="laClave"
 */
public final class PasswordUtil {

    
    private static final int COSTO = 12;

    private PasswordUtil() {
    }

    public static String hashear(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(COSTO));
    }

    /** true si la contraseña corresponde al hash, con un hash vacio o mal formado devuelve false */
    public static boolean verificar(String password, String hash) {
        if (password == null || hash == null || !hash.startsWith("$2")) {
            return false;
        }
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: PasswordUtil <contraseña>");
            System.exit(1);
        }
        System.out.println(hashear(args[0]));
    }
}
