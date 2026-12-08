package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.modelo.Materia;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** normalizacion y validacion de materias, sin base */
class MateriaServiceTest {

    private static Materia materia(String codigo, String nombre, String descripcion) {
        Materia m = new Materia();
        m.setCodigo(codigo);
        m.setNombre(nombre);
        m.setDescripcion(descripcion);
        return m;
    }

    @Test
    void normalizarLimpiaEspaciosYPasaElCodigoAMayusculas() {
        Materia m = materia(" prog1 ", " Programación I ", "");
        MateriaService.normalizar(m);
        assertEquals("PROG1", m.getCodigo());
        assertEquals("Programación I", m.getNombre());
        assertNull(m.getDescripcion());
    }

    @Test
    void materiaCompletaNoTieneErrores() {
        assertTrue(MateriaService.validar(materia("PROG1", "Programación I", "Primer año")).isEmpty());
    }

    @Test
    void codigoYNombreSonObligatorios() {
        Materia m = materia(null, "  ", null);
        MateriaService.normalizar(m);
        List<String> errores = MateriaService.validar(m);
        assertEquals(2, errores.size());
        assertTrue(errores.get(0).contains("código"));
        assertTrue(errores.get(1).contains("nombre"));
    }

    @Test
    void respetaElLargoDeLasColumnas() {
        assertEquals(3, MateriaService.validar(materia("X".repeat(21), "N".repeat(121), "D".repeat(256))).size());
        assertTrue(MateriaService.validar(materia("X".repeat(20), "N".repeat(120), "D".repeat(255))).isEmpty());
    }

    @Test
    void laBajaPideMotivo() {
        MateriaService servicio = new MateriaService();
        assertThrows(ValidacionException.class, () -> servicio.darDeBaja(1, "", 1));
        assertThrows(ValidacionException.class, () -> servicio.darDeBaja(1, null, 1));
    }

    @Test
    void guardarConErroresNoVaALaBase() {
        ValidacionException e = assertThrows(ValidacionException.class,
                () -> new MateriaService().guardar(materia(" ", null, null), 1));
        assertEquals(2, e.getErrores().size());
    }
}
