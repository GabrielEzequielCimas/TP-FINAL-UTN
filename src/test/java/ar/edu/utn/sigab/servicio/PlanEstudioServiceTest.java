package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.modelo.PlanEstudio;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** normalizacion y validacion de planes de estudio, sin base */
class PlanEstudioServiceTest {

    private static PlanEstudio plan(String codigo, String nombre, Integer carreraId, Integer anio) {
        PlanEstudio p = new PlanEstudio();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setCarreraId(carreraId);
        p.setAnioVigencia(anio);
        return p;
    }

    @Test
    void normalizarLimpiaEspaciosYPasaElCodigoAMayusculas() {
        PlanEstudio p = plan("  tup-2024 ", "  Plan 2024  ", 1, 2024);
        PlanEstudioService.normalizar(p);
        assertEquals("TUP-2024", p.getCodigo());
        assertEquals("Plan 2024", p.getNombre());
    }

    @Test
    void planCompletoNoTieneErrores() {
        assertTrue(PlanEstudioService.validar(plan("TUP-2024", "Plan 2024", 1, 2024)).isEmpty());
    }

    @Test
    void codigoNombreCarreraYAnioSonObligatorios() {
        PlanEstudio p = plan("  ", null, null, null);
        PlanEstudioService.normalizar(p);
        List<String> errores = PlanEstudioService.validar(p);
        assertEquals(4, errores.size());
        assertTrue(errores.get(0).contains("código"));
        assertTrue(errores.get(1).contains("nombre"));
        assertTrue(errores.get(2).contains("carrera"));
        assertTrue(errores.get(3).contains("año"));
    }

    @Test
    void respetaElLargoDeLasColumnas() {
        assertEquals(2, PlanEstudioService.validar(plan("X".repeat(21), "N".repeat(121), 1, 2024)).size());
        assertTrue(PlanEstudioService.validar(plan("X".repeat(20), "N".repeat(120), 1, 2024)).isEmpty());
    }

    @Test
    void elAnioDeVigenciaTieneQueSerRazonable() {
        assertEquals(1, PlanEstudioService.validar(plan("A", "A", 1, 1949)).size());
        assertEquals(1, PlanEstudioService.validar(plan("A", "A", 1, 2101)).size());
        assertTrue(PlanEstudioService.validar(plan("A", "A", 1, 1950)).isEmpty());
        assertTrue(PlanEstudioService.validar(plan("A", "A", 1, 2100)).isEmpty());
    }

    @Test
    void elAnioDeLaMateriaVaDeUnoALaDuracionDeLaCarrera() {
        assertEquals(1, PlanEstudioService.validarAnioNivel(null, 2).size());
        assertEquals(1, PlanEstudioService.validarAnioNivel(0, 2).size());
        assertEquals(1, PlanEstudioService.validarAnioNivel(3, 2).size());
        assertTrue(PlanEstudioService.validarAnioNivel(1, 2).isEmpty());
        assertTrue(PlanEstudioService.validarAnioNivel(2, 2).isEmpty());
    }

    @Test
    void laBajaPideMotivo() {
        // falla antes de llegar a la base
        PlanEstudioService servicio = new PlanEstudioService();
        assertThrows(ValidacionException.class, () -> servicio.darDeBaja(1, "   ", 1));
        assertThrows(ValidacionException.class, () -> servicio.darDeBaja(1, null, 1));
    }

    @Test
    void asignarSinMateriaNoVaALaBase() {
        assertThrows(ValidacionException.class, () -> new PlanEstudioService().asignarMateria(1, null, 1, 1));
    }

    @Test
    void guardarConErroresNoVaALaBase() {
        ValidacionException e = assertThrows(ValidacionException.class,
                () -> new PlanEstudioService().guardar(plan("", "", null, null), 1));
        assertEquals(4, e.getErrores().size());
    }
}
