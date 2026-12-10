package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.config.RegistroDuplicadoException;
import ar.edu.utn.sigab.config.Transaccion;
import ar.edu.utn.sigab.dao.AuditoriaDao;
import ar.edu.utn.sigab.dao.CarreraDao;
import ar.edu.utn.sigab.dao.MateriaDao;
import ar.edu.utn.sigab.dao.PlanEstudioDao;
import ar.edu.utn.sigab.modelo.Carrera;
import ar.edu.utn.sigab.modelo.Materia;
import ar.edu.utn.sigab.modelo.PlanEstudio;
import ar.edu.utn.sigab.modelo.PlanEstudioMateria;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** abm de planes de estudio y sus materias (r2), cada cambio va a auditoria en la misma transaccion */
public class PlanEstudioService {

    // largos de columnas de la tabla plan_estudio
    static final int LARGO_CODIGO = 20;
    static final int LARGO_NOMBRE = 120;
    // rango razonable para el año de vigencia, la columna YEAR admite 1901 a 2155
    static final int ANIO_MINIMO = 1950;
    static final int ANIO_MAXIMO = 2100;

    private static final String TABLA = "plan_estudio";
    private static final String TABLA_MATERIAS = "plan_estudio_materia";

    private final PlanEstudioDao planDao = new PlanEstudioDao();
    private final CarreraDao carreraDao = new CarreraDao();
    private final MateriaDao materiaDao = new MateriaDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    /** ver {@link PlanEstudioDao#listar}, ignora texto vacio y estado desconocido */
    public List<PlanEstudio> listar(String texto, Integer carreraId, String estado) {
        String t = Campos.limpiar(texto);
        String e = Campos.estadoFiltroMasculino(estado);
        return Transaccion.consultar(con -> planDao.listar(con, t, carreraId, e));
    }

    public Optional<PlanEstudio> buscar(int planEstudioId) {
        return Transaccion.consultar(con -> planDao.buscarPorId(con, planEstudioId));
    }

    public List<PlanEstudioMateria> listarMaterias(int planEstudioId) {
        return Transaccion.consultar(con -> planDao.listarMaterias(con, planEstudioId));
    }

    /** valida, da de alta o modifica el plan, registra auditoria, devuelve id */
    public int guardar(PlanEstudio p, int usuarioId) {
        normalizar(p);
        List<String> errores = validar(p);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        try {
            return Transaccion.ejecutar(con -> {
                if (p.isNuevo()) {
                    carreraActiva(con, p.getCarreraId());
                    p.setPlanEstudioId(planDao.insertar(con, p));
                    auditoriaDao.registrarUsuario(con, usuarioId, "ALTA", TABLA, describir(p));
                } else {
                    PlanEstudio actual = planDao.buscarPorId(con, p.getPlanEstudioId())
                            .orElseThrow(() -> new ValidacionException("El plan de estudio no existe."));
                    // la carrera solo se revisa si la cambian, y no se puede cambiar con estudiantes inscriptos
                    if (!actual.getCarreraId().equals(p.getCarreraId())) {
                        carreraActiva(con, p.getCarreraId());
                        if (planDao.contarEstudiantesActivos(con, p.getPlanEstudioId()) > 0) {
                            throw new ValidacionException(
                                    "No se puede cambiar la carrera de un plan con estudiantes asociados.");
                        }
                    }
                    planDao.actualizar(con, p);
                    auditoriaDao.registrarUsuario(con, usuarioId, "MODIFICACION", TABLA, describir(p));
                }
                return p.getPlanEstudioId();
            });
        } catch (RegistroDuplicadoException e) {
            throw new ValidacionException("Ya existe un plan de estudio con ese código.");
        }
    }

    public void darDeBaja(int planEstudioId, String motivo, int usuarioId) {
        String m = Campos.motivo(motivo);
        Transaccion.ejecutar(con -> {
            PlanEstudio p = buscarParaCambiarEstado(con, planEstudioId, "inactivo");
            int estudiantes = planDao.contarEstudiantesActivos(con, planEstudioId);
            if (estudiantes > 0) {
                throw new ValidacionException("El plan " + p.getCodigo() + " tiene " + estudiantes
                        + " estudiante(s) activo(s) asociado(s), no se puede dar de baja.");
            }
            planDao.cambiarEstado(con, planEstudioId, "inactivo");
            auditoriaDao.registrarUsuario(con, usuarioId, "BAJA", TABLA, describir(p) + ". Motivo: " + m);
            return null;
        });
    }

    public void reactivar(int planEstudioId, int usuarioId) {
        Transaccion.ejecutar(con -> {
            PlanEstudio p = buscarParaCambiarEstado(con, planEstudioId, "activo");
            carreraActiva(con, p.getCarreraId());
            planDao.cambiarEstado(con, planEstudioId, "activo");
            auditoriaDao.registrarUsuario(con, usuarioId, "REACTIVACION", TABLA, describir(p));
            return null;
        });
    }

    /** asocia una materia activa al plan en el año indicado, si estuvo antes y se quito la reactiva */
    public void asignarMateria(int planEstudioId, Integer materiaId, Integer anioNivel, int usuarioId) {
        if (materiaId == null) {
            throw new ValidacionException("Hay que elegir una materia.");
        }
        Transaccion.ejecutar(con -> {
            PlanEstudio p = planDao.buscarPorId(con, planEstudioId)
                    .filter(PlanEstudio::isActivo)
                    .orElseThrow(() -> new ValidacionException("El plan de estudio no existe o está dado de baja."));
            Materia m = materiaDao.buscarPorId(con, materiaId)
                    .filter(Materia::isActiva)
                    .orElseThrow(() -> new ValidacionException("La materia no existe o está dada de baja."));
            Carrera c = carreraDao.buscarPorId(con, p.getCarreraId()).orElseThrow();
            List<String> errores = validarAnioNivel(anioNivel, c.getDuracionAnios());
            if (!errores.isEmpty()) {
                throw new ValidacionException(errores);
            }

            Optional<PlanEstudioMateria> previa = planDao.buscarMateria(con, planEstudioId, materiaId);
            if (previa.isPresent() && previa.get().isActivo()) {
                throw new ValidacionException("La materia " + m.getCodigo() + " ya está en el plan.");
            }
            if (previa.isPresent()) {
                planDao.reactivarMateria(con, planEstudioId, materiaId, anioNivel);
            } else {
                planDao.insertarMateria(con, planEstudioId, materiaId, anioNivel);
            }
            auditoriaDao.registrarUsuario(con, usuarioId, "ASIGNACION", TABLA_MATERIAS,
                    "Plan " + p.getCodigo() + ", materia " + m.getCodigo() + " en " + anioNivel + "° año");
            return null;
        });
    }

    /** saca la materia del plan si ningun estudiante del plan tiene registros en ella */
    public void quitarMateria(int planEstudioId, int materiaId, int usuarioId) {
        Transaccion.ejecutar(con -> {
            PlanEstudio p = planDao.buscarPorId(con, planEstudioId)
                    .orElseThrow(() -> new ValidacionException("El plan de estudio no existe."));
            PlanEstudioMateria pm = planDao.buscarMateria(con, planEstudioId, materiaId)
                    .filter(PlanEstudioMateria::isActivo)
                    .orElseThrow(() -> new ValidacionException("La materia no está asociada al plan."));
            if (planDao.contarRegistrosAcademicos(con, planEstudioId, materiaId) > 0) {
                throw new ValidacionException("No se puede quitar " + pm.getMateriaCodigo()
                        + ", hay estudiantes del plan con registros académicos en esa materia.");
            }
            planDao.quitarMateria(con, planEstudioId, materiaId);
            auditoriaDao.registrarUsuario(con, usuarioId, "QUITAR", TABLA_MATERIAS,
                    "Plan " + p.getCodigo() + ", materia " + pm.getMateriaCodigo());
            return null;
        });
    }

    private PlanEstudio buscarParaCambiarEstado(Connection con, int planEstudioId, String estado) throws SQLException {
        PlanEstudio p = planDao.buscarPorId(con, planEstudioId)
                .orElseThrow(() -> new ValidacionException("El plan de estudio no existe."));
        if (estado.equals(p.getEstado())) {
            throw new ValidacionException("El plan " + p.getCodigo() + " ya está " + estado + ".");
        }
        return p;
    }

    private void carreraActiva(Connection con, int carreraId) throws SQLException {
        carreraDao.buscarPorId(con, carreraId)
                .filter(Carrera::isActiva)
                .orElseThrow(() -> new ValidacionException("La carrera no existe o está dada de baja."));
    }

    /** limpia el formulario, saca espacios, codigo en mayusculas */
    static void normalizar(PlanEstudio p) {
        p.setCodigo(Campos.codigo(p.getCodigo()));
        p.setNombre(Campos.limpiar(p.getNombre()));
    }

    /** devuelve errores, lista vacia si esta todo bien, llamar despues de normalizar() */
    static List<String> validar(PlanEstudio p) {
        List<String> errores = new ArrayList<>();
        Campos.obligatorio(errores, p.getCodigo(), "código", LARGO_CODIGO);
        Campos.obligatorio(errores, p.getNombre(), "nombre", LARGO_NOMBRE);
        if (p.getCarreraId() == null) {
            errores.add("Hay que elegir la carrera.");
        }
        Integer anio = p.getAnioVigencia();
        if (anio == null || anio < ANIO_MINIMO || anio > ANIO_MAXIMO) {
            errores.add("El año de vigencia tiene que estar entre " + ANIO_MINIMO + " y " + ANIO_MAXIMO + ".");
        }
        return errores;
    }

    /** el año de la materia va de 1 a la duracion de la carrera */
    static List<String> validarAnioNivel(Integer anioNivel, int duracionCarrera) {
        List<String> errores = new ArrayList<>();
        if (anioNivel == null || anioNivel < 1 || anioNivel > duracionCarrera) {
            errores.add("El año de la materia tiene que estar entre 1 y " + duracionCarrera
                    + ", la duración de la carrera.");
        }
        return errores;
    }

    private static String describir(PlanEstudio p) {
        return "Plan " + p.getPlanEstudioId() + " " + p.getCodigo() + " - " + p.getNombre();
    }
}
