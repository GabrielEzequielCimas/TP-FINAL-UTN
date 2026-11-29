package ar.edu.utn.sigab.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Hash de contraseñas con BCrypt. En la base nunca se guarda la contraseña, solo el hash.
 *
 * Para generar el hash de una clave nueva:
 *   mvn -q compile exec:java -Dexec.mainClass=ar.edu.utn.sigab.util.PasswordUtil -Dexec.args="laClave"
 */
public final class PasswordUtil {

    /** Cuanto más alto, más lento de calcular (y de adivinar por fuerza bruta). */
    private static final int COSTO = 12;

    private PasswordUtil() {
    }

    public static String hashear(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(COSTO));
    }

    /** true si la contraseña corresponde al hash. Con un hash vacío o mal formado devuelve false. */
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
