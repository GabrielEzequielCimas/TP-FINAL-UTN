package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.config.RegistroDuplicadoException;
import ar.edu.utn.sigab.config.Transaccion;
import ar.edu.utn.sigab.dao.AuditoriaDao;
import ar.edu.utn.sigab.dao.MateriaDao;
import ar.edu.utn.sigab.modelo.Materia;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** abm de materias (r2), cada cambio va a auditoria en la misma transaccion */
public class MateriaService {

    // largos de columnas de la tabla materia
    static final int LARGO_CODIGO = 20;
    static final int LARGO_NOMBRE = 120;
    static final int LARGO_DESCRIPCION = 255;

    private static final String TABLA = "materia";

    private final MateriaDao materiaDao = new MateriaDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    /** ver {@link MateriaDao#listar}, ignora texto vacio y estado desconocido */
    public List<Materia> listar(String texto, String estado) {
        String t = Campos.limpiar(texto);
        String e = Campos.estadoFiltro(estado);
        return Transaccion.consultar(con -> materiaDao.listar(con, t, e));
    }

    public Optional<Materia> buscar(int materiaId) {
        return Transaccion.consultar(con -> materiaDao.buscarPorId(con, materiaId));
    }

    /** valida, da de alta o modifica la materia, registra auditoria, devuelve id */
    public int guardar(Materia m, int usuarioId) {
        normalizar(m);
        List<String> errores = validar(m);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        try {
            return Transaccion.ejecutar(con -> {
                if (m.isNueva()) {
                    m.setMateriaId(materiaDao.insertar(con, m));
                    auditoriaDao.registrarUsuario(con, usuarioId, "ALTA", TABLA, describir(m));
                } else {
                    if (!materiaDao.actualizar(con, m)) {
                        throw new ValidacionException("La materia no existe.");
                    }
                    auditoriaDao.registrarUsuario(con, usuarioId, "MODIFICACION", TABLA, describir(m));
                }
                return m.getMateriaId();
            });
        } catch (RegistroDuplicadoException e) {
            // en materia solo el codigo es unique
            throw new ValidacionException("Ya existe una materia con ese código.");
        }
    }

    public void darDeBaja(int materiaId, String motivo, int usuarioId) {
        String m = Campos.motivo(motivo);
        cambiarEstado(materiaId, "inactiva", "BAJA", "Motivo: " + m, usuarioId);
    }

    public void reactivar(int materiaId, int usuarioId) {
        cambiarEstado(materiaId, "activa", "REACTIVACION", null, usuarioId);
    }

    private void cambiarEstado(int materiaId, String estado, String operacion, String extra, int usuarioId) {
        Transaccion.ejecutar(con -> {
            Materia m = materiaDao.buscarPorId(con, materiaId)
                    .orElseThrow(() -> new ValidacionException("La materia no existe."));
            if (estado.equals(m.getEstado())) {
                throw new ValidacionException("La materia " + m.getCodigo() + " ya está " + estado + ".");
            }
            materiaDao.cambiarEstado(con, materiaId, estado);
            String detalle = describir(m) + (extra == null ? "" : ". " + extra);
            auditoriaDao.registrarUsuario(con, usuarioId, operacion, TABLA, detalle);
            return null;
        });
    }

    /** limpia el formulario, saca espacios, codigo en mayusculas, descripcion vacia queda null */
    static void normalizar(Materia m) {
        m.setCodigo(Campos.codigo(m.getCodigo()));
        m.setNombre(Campos.limpiar(m.getNombre()));
        m.setDescripcion(Campos.limpiar(m.getDescripcion()));
    }

    /** devuelve errores, lista vacia si esta todo bien, llamar despues de normalizar() */
    static List<String> validar(Materia m) {
        List<String> errores = new ArrayList<>();
        Campos.obligatorio(errores, m.getCodigo(), "código", LARGO_CODIGO);
        Campos.obligatorio(errores, m.getNombre(), "nombre", LARGO_NOMBRE);
        Campos.largo(errores, m.getDescripcion(), "descripción", LARGO_DESCRIPCION);
        return errores;
    }

    private static String describir(Materia m) {
        return "Materia " + m.getMateriaId() + " " + m.getCodigo() + " - " + m.getNombre();
    }
}
