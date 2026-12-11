package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.config.RegistroDuplicadoException;
import ar.edu.utn.sigab.config.Transaccion;
import ar.edu.utn.sigab.dao.AuditoriaDao;
import ar.edu.utn.sigab.dao.CarreraDao;
import ar.edu.utn.sigab.dao.EstudianteDao;
import ar.edu.utn.sigab.dao.PlanEstudioDao;
import ar.edu.utn.sigab.modelo.Carrera;
import ar.edu.utn.sigab.modelo.Estudiante;
import ar.edu.utn.sigab.modelo.PlanEstudio;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/** abm de estudiantes (r2), cada cambio va a auditoria en la misma transaccion */
public class EstudianteService {

    // largos de columnas de la tabla estudiante
    static final int LARGO_NOMBRE = 80;
    static final int LARGO_EMAIL = 120;
    static final int LARGO_TELEFONO = 30;

    private static final Pattern DNI = Pattern.compile("\\d{7,8}");
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    // numeros con espacios, guiones, parentesis o + adelante
    private static final Pattern TELEFONO = Pattern.compile("\\+?[0-9 ()-]{6,29}");

    private static final String TABLA = "estudiante";

    private final EstudianteDao estudianteDao = new EstudianteDao();
    private final PlanEstudioDao planDao = new PlanEstudioDao();
    private final CarreraDao carreraDao = new CarreraDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    /** ver {@link EstudianteDao#listar}, ignora texto vacio y estado desconocido */
    public List<Estudiante> listar(String texto, Integer carreraId, Integer planId, String estado) {
        String t = Campos.limpiar(texto);
        String e = Campos.estadoFiltroMasculino(estado);
        return Transaccion.consultar(con -> estudianteDao.listar(con, t, carreraId, planId, e));
    }

    public Optional<Estudiante> buscar(int estudianteId) {
        return Transaccion.consultar(con -> estudianteDao.buscarPorId(con, estudianteId));
    }

    /** valida, da de alta con legajo nuevo o modifica, registra auditoria, devuelve id */
    public int guardar(Estudiante e, int usuarioId) {
        normalizar(e);
        List<String> errores = validar(e);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        try {
            return Transaccion.ejecutar(con -> {
                if (e.isNuevo()) {
                    planActivo(con, e.getPlanEstudioId());
                    e.setLegajo(estudianteDao.siguienteLegajo(con, Year.now().getValue()));
                    e.setEstudianteId(estudianteDao.insertar(con, e));
                    auditoriaDao.registrarUsuario(con, usuarioId, "ALTA", TABLA, describir(e));
                } else {
                    Estudiante actual = estudianteDao.buscarPorId(con, e.getEstudianteId())
                            .orElseThrow(() -> new ValidacionException("El estudiante no existe."));
                    // el plan se revisa solo si lo cambian
                    if (!actual.getPlanEstudioId().equals(e.getPlanEstudioId())) {
                        planActivo(con, e.getPlanEstudioId());
                    }
                    e.setLegajo(actual.getLegajo());
                    estudianteDao.actualizar(con, e);
                    auditoriaDao.registrarUsuario(con, usuarioId, "MODIFICACION", TABLA, describir(e));
                }
                return e.getEstudianteId();
            });
        } catch (RegistroDuplicadoException ex) {
            throw new ValidacionException(mensajeDuplicado(ex.getMessage()));
        }
    }

    public void darDeBaja(int estudianteId, String motivo, int usuarioId) {
        String m = Campos.motivo(motivo);
        Transaccion.ejecutar(con -> {
            Estudiante e = buscarParaCambiarEstado(con, estudianteId, "inactivo");
            estudianteDao.cambiarEstado(con, estudianteId, "inactivo");
            auditoriaDao.registrarUsuario(con, usuarioId, "BAJA", TABLA, describir(e) + ". Motivo: " + m);
            return null;
        });
    }

    public void reactivar(int estudianteId, int usuarioId) {
        Transaccion.ejecutar(con -> {
            Estudiante e = buscarParaCambiarEstado(con, estudianteId, "activo");
            planActivo(con, e.getPlanEstudioId());
            estudianteDao.cambiarEstado(con, estudianteId, "activo");
            auditoriaDao.registrarUsuario(con, usuarioId, "REACTIVACION", TABLA, describir(e));
            return null;
        });
    }

    private Estudiante buscarParaCambiarEstado(Connection con, int estudianteId, String estado) throws SQLException {
        Estudiante e = estudianteDao.buscarPorId(con, estudianteId)
                .orElseThrow(() -> new ValidacionException("El estudiante no existe."));
        if (estado.equals(e.getEstado())) {
            throw new ValidacionException("El estudiante " + e.getLegajo() + " ya está " + estado + ".");
        }
        return e;
    }

    /** el plan y su carrera tienen que estar activos */
    private void planActivo(Connection con, int planId) throws SQLException {
        PlanEstudio p = planDao.buscarPorId(con, planId)
                .filter(PlanEstudio::isActivo)
                .orElseThrow(() -> new ValidacionException("El plan de estudio no existe o está dado de baja."));
        carreraDao.buscarPorId(con, p.getCarreraId())
                .filter(Carrera::isActiva)
                .orElseThrow(() -> new ValidacionException("La carrera del plan está dada de baja."));
    }

    /** limpia el formulario, dni sin puntos ni espacios, email en minuscula */
    static void normalizar(Estudiante e) {
        e.setNombre(Campos.limpiar(e.getNombre()));
        e.setApellido(Campos.limpiar(e.getApellido()));
        String dni = Campos.limpiar(e.getDni());
        e.setDni(dni == null ? null : dni.replace(".", "").replace(" ", ""));
        String email = Campos.limpiar(e.getEmail());
        e.setEmail(email == null ? null : email.toLowerCase(Locale.ROOT));
        e.setTelefono(Campos.limpiar(e.getTelefono()));
    }

    /** devuelve errores, lista vacia si esta todo bien, llamar despues de normalizar() */
    static List<String> validar(Estudiante e) {
        List<String> errores = new ArrayList<>();
        Campos.obligatorio(errores, e.getNombre(), "nombre", LARGO_NOMBRE);
        Campos.obligatorio(errores, e.getApellido(), "apellido", LARGO_NOMBRE);
        if (e.getDni() == null || !DNI.matcher(e.getDni()).matches()) {
            errores.add("El DNI tiene que tener 7 u 8 números.");
        }
        Campos.obligatorio(errores, e.getEmail(), "correo electrónico", LARGO_EMAIL);
        if (e.getEmail() != null && !EMAIL.matcher(e.getEmail()).matches()) {
            errores.add("El correo electrónico no tiene un formato válido.");
        }
        Campos.obligatorio(errores, e.getTelefono(), "teléfono", LARGO_TELEFONO);
        if (e.getTelefono() != null && !TELEFONO.matcher(e.getTelefono()).matches()) {
            errores.add("El teléfono solo puede tener números, espacios, guiones, paréntesis y un + adelante.");
        }
        if (e.getPlanEstudioId() == null) {
            errores.add("Hay que elegir el plan de estudio.");
        }
        return errores;
    }

    /** arma el mensaje segun la clave unique que salto */
    static String mensajeDuplicado(String error) {
        if (error.contains("uq_estudiante_dni")) {
            return "Ya hay un estudiante con ese DNI.";
        }
        if (error.contains("uq_estudiante_email")) {
            return "Ya hay un estudiante con ese correo electrónico.";
        }
        if (error.contains("uq_estudiante_telefono")) {
            return "Ya hay un estudiante con ese teléfono.";
        }
        return "Ya hay un estudiante con esos datos.";
    }

    private static String describir(Estudiante e) {
        return "Estudiante " + e.getEstudianteId() + " legajo " + e.getLegajo() + " - " + e.getApellido()
                + ", " + e.getNombre() + " DNI " + e.getDni();
    }
}
