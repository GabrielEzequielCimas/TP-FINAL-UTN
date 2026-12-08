package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.modelo.Carrera;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** normalizacion y validacion de carreras, sin base */
class CarreraServiceTest {

    private static Carrera carrera(String codigo, String nombre, Integer duracion, String descripcion) {
        Carrera c = new Carrera();
        c.setCodigo(codigo);
        c.setNombre(nombre);
        c.setDuracionAnios(duracion);
        c.setDescripcion(descripcion);
        return c;
    }

    @Test
    void normalizarLimpiaEspaciosYPasaElCodigoAMayusculas() {
        Carrera c = carrera("  tup ", "  Tecnicatura Universitaria en Programación  ", 2, "   ");
        CarreraService.normalizar(c);
        assertEquals("TUP", c.getCodigo());
        assertEquals("Tecnicatura Universitaria en Programación", c.getNombre());
        assertNull(c.getDescripcion());
    }

    @Test
    void carreraCompletaNoTieneErrores() {
        Carrera c = carrera("TUP", "Tecnicatura Universitaria en Programación", 2, null);
        assertTrue(CarreraService.validar(c).isEmpty());
    }

    @Test
    void codigoYNombreSonObligatorios() {
        Carrera c = carrera("  ", null, 2, null);
        CarreraService.normalizar(c);
        List<String> errores = CarreraService.validar(c);
        assertEquals(2, errores.size());
        assertTrue(errores.get(0).contains("código"));
        assertTrue(errores.get(1).contains("nombre"));
    }

    @Test
    void respetaElLargoDeLasColumnas() {
        Carrera c = carrera("X".repeat(21), "N".repeat(121), 2, "D".repeat(256));
        assertEquals(3, CarreraService.validar(c).size());

        Carrera justo = carrera("X".repeat(20), "N".repeat(120), 2, "D".repeat(255));
        assertTrue(CarreraService.validar(justo).isEmpty());
    }

    @Test
    void laDuracionVaDeUnoADiez() {
        assertEquals(1, CarreraService.validar(carrera("A", "A", null, null)).size());
        assertEquals(1, CarreraService.validar(carrera("A", "A", 0, null)).size());
        assertEquals(1, CarreraService.validar(carrera("A", "A", 11, null)).size());
        assertTrue(CarreraService.validar(carrera("A", "A", 1, null)).isEmpty());
        assertTrue(CarreraService.validar(carrera("A", "A", 10, null)).isEmpty());
    }

    @Test
    void laBajaPideMotivo() {
        // falla antes de llegar a la base
        CarreraService servicio = new CarreraService();
        assertThrows(ValidacionException.class, () -> servicio.darDeBaja(1, "   ", 1));
        assertThrows(ValidacionException.class, () -> servicio.darDeBaja(1, null, 1));
        assertThrows(ValidacionException.class, () -> servicio.darDeBaja(1, "m".repeat(256), 1));
    }

    @Test
    void guardarConErroresNoVaALaBase() {
        ValidacionException e = assertThrows(ValidacionException.class,
                () -> new CarreraService().guardar(carrera("", "", 0, null), 1));
        assertEquals(3, e.getErrores().size());
    }
}
