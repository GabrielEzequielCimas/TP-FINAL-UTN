package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.modelo.Estudiante;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** normalizacion y validacion de estudiantes, sin base */
class EstudianteServiceTest {

    private static Estudiante estudiante(String nombre, String apellido, String dni, String email,
                                         String telefono, Integer planId) {
        Estudiante e = new Estudiante();
        e.setNombre(nombre);
        e.setApellido(apellido);
        e.setDni(dni);
        e.setEmail(email);
        e.setTelefono(telefono);
        e.setPlanEstudioId(planId);
        return e;
    }

    private static Estudiante valido() {
        return estudiante("Lucía", "Fernández", "41000001", "lucia@mail.com", "11 5555-0001", 1);
    }

    @Test
    void normalizarSacaPuntosDelDniYPasaElCorreoAMinuscula() {
        Estudiante e = estudiante("  Lucía ", " Fernández  ", " 41.000.001 ", " Lucia@Mail.COM ", " 11 5555-0001 ", 1);
        EstudianteService.normalizar(e);
        assertEquals("Lucía", e.getNombre());
        assertEquals("Fernández", e.getApellido());
        assertEquals("41000001", e.getDni());
        assertEquals("lucia@mail.com", e.getEmail());
        assertEquals("11 5555-0001", e.getTelefono());
    }

    @Test
    void estudianteCompletoNoTieneErrores() {
        assertTrue(EstudianteService.validar(valido()).isEmpty());
    }

    @Test
    void todosLosCamposSonObligatorios() {
        Estudiante e = estudiante(" ", null, "", null, "  ", null);
        EstudianteService.normalizar(e);
        List<String> errores = EstudianteService.validar(e);
        assertEquals(6, errores.size());
    }

    @Test
    void elDniTieneSieteUOchoNumeros() {
        Estudiante e = valido();
        e.setDni("123456");
        assertEquals(1, EstudianteService.validar(e).size());
        e.setDni("123456789");
        assertEquals(1, EstudianteService.validar(e).size());
        e.setDni("4100000A");
        assertEquals(1, EstudianteService.validar(e).size());
        e.setDni("1234567");
        assertTrue(EstudianteService.validar(e).isEmpty());
    }

    @Test
    void elCorreoTieneQueTenerFormatoValido() {
        Estudiante e = valido();
        e.setEmail("lucia.mail.com");
        assertEquals(1, EstudianteService.validar(e).size());
        e.setEmail("lucia@mail");
        assertEquals(1, EstudianteService.validar(e).size());
    }

    @Test
    void elTelefonoAceptaNumerosYSeparadores() {
        Estudiante e = valido();
        e.setTelefono("+54 (11) 5555-0001");
        assertTrue(EstudianteService.validar(e).isEmpty());
        e.setTelefono("11-CASA");
        assertEquals(1, EstudianteService.validar(e).size());
        e.setTelefono("123");
        assertEquals(1, EstudianteService.validar(e).size());
    }

    @Test
    void respetaElLargoDeLasColumnas() {
        Estudiante e = valido();
        e.setNombre("N".repeat(81));
        e.setApellido("A".repeat(81));
        assertEquals(2, EstudianteService.validar(e).size());
    }

    @Test
    void elMensajeDeDuplicadoNombraElCampo() {
        assertTrue(EstudianteService.mensajeDuplicado("Duplicate entry for key 'estudiante.uq_estudiante_dni'").contains("DNI"));
        assertTrue(EstudianteService.mensajeDuplicado("... uq_estudiante_email").contains("correo"));
        assertTrue(EstudianteService.mensajeDuplicado("... uq_estudiante_telefono").contains("teléfono"));
    }

    @Test
    void laBajaPideMotivo() {
        // falla antes de llegar a la base
        assertThrows(ValidacionException.class, () -> new EstudianteService().darDeBaja(1, " ", 1));
    }

    @Test
    void guardarConErroresNoVaALaBase() {
        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> new EstudianteService().guardar(estudiante("", "", "", "", "", null), 1));
        assertEquals(6, ex.getErrores().size());
    }
}
