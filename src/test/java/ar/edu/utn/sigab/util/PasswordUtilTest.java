package ar.edu.utn.sigab.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    void aceptaLaClaveCorrectaYRechazaOtra() {
        String hash = PasswordUtil.hashear("Admin1234!");

        assertTrue(PasswordUtil.verificar("Admin1234!", hash));
        assertFalse(PasswordUtil.verificar("admin1234!", hash));
        assertFalse(hash.contains("Admin1234!"));
    }

    @Test
    void mismaClaveDaHashesDistintos() {
        // Cada hash lleva su propia "sal" al azar
        assertNotEquals(PasswordUtil.hashear("Admin1234!"), PasswordUtil.hashear("Admin1234!"));
    }

    @Test
    void hashVacioOMalFormadoNoValida() {
        assertFalse(PasswordUtil.verificar("Admin1234!", null));
        assertFalse(PasswordUtil.verificar("Admin1234!", ""));
        assertFalse(PasswordUtil.verificar("Admin1234!", "Admin1234!"));
        assertFalse(PasswordUtil.verificar(null, PasswordUtil.hashear("x")));
    }
}
