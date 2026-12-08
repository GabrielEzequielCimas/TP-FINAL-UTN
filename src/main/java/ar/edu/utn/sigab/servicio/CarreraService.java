package ar.edu.utn.sigab.servicio;

import ar.edu.utn.sigab.config.RegistroDuplicadoException;
import ar.edu.utn.sigab.config.Transaccion;
import ar.edu.utn.sigab.dao.AuditoriaDao;
import ar.edu.utn.sigab.dao.CarreraDao;
import ar.edu.utn.sigab.modelo.Carrera;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** abm de carreras (r2), cada cambio va a auditoria en la misma transaccion */
public class CarreraService {

    // largos de columnas de la tabla carrera
    static final int LARGO_CODIGO = 20;
    static final int LARGO_NOMBRE = 120;
    static final int LARGO_DESCRIPCION = 255;
    static final int DURACION_MINIMA = 1;
    static final int DURACION_MAXIMA = 10;

    private static final String TABLA = "carrera";

    private final CarreraDao carreraDao = new CarreraDao();
    private final AuditoriaDao auditoriaDao = new AuditoriaDao();

    /** ver {@link CarreraDao#listar}, ignora texto vacio y estado desconocido */
    public List<Carrera> listar(String texto, String estado) {
        String t = Campos.limpiar(texto);
        String e = Campos.estadoFiltro(estado);
        return Transaccion.consultar(con -> carreraDao.listar(con, t, e));
    }

    public Optional<Carrera> buscar(int carreraId) {
        return Transaccion.consultar(con -> carreraDao.buscarPorId(con, carreraId));
    }

    /** valida, da de alta o modifica la carrera, registra auditoria, devuelve id */
    public int guardar(Carrera c, int usuarioId) {
        normalizar(c);
        List<String> errores = validar(c);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        try {
            return Transaccion.ejecutar(con -> {
                if (c.isNueva()) {
                    c.setCarreraId(carreraDao.insertar(con, c));
                    auditoriaDao.registrarUsuario(con, usuarioId, "ALTA", TABLA, describir(c));
                } else {
                    if (!carreraDao.actualizar(con, c)) {
                        throw new ValidacionException("La carrera no existe.");
                    }
                    auditoriaDao.registrarUsuario(con, usuarioId, "MODIFICACION", TABLA, describir(c));
                }
                return c.getCarreraId();
            });
        } catch (RegistroDuplicadoException e) {
            String campo = e.getMessage().contains("uq_carrera_nombre") ? "nombre" : "código";
            throw new ValidacionException("Ya existe una carrera con ese " + campo + ".");
        }
    }

    public void darDeBaja(int carreraId, String motivo, int usuarioId) {
        String m = Campos.motivo(motivo);
        cambiarEstado(carreraId, "inactiva", "BAJA", "Motivo: " + m, usuarioId);
    }

    public void reactivar(int carreraId, int usuarioId) {
        cambiarEstado(carreraId, "activa", "REACTIVACION", null, usuarioId);
    }

    private void cambiarEstado(int carreraId, String estado, String operacion, String extra, int usuarioId) {
        Transaccion.ejecutar(con -> {
            Carrera c = carreraDao.buscarPorId(con, carreraId)
                    .orElseThrow(() -> new ValidacionException("La carrera no existe."));
            if (estado.equals(c.getEstado())) {
                throw new ValidacionException("La carrera " + c.getCodigo() + " ya está " + estado + ".");
            }
            carreraDao.cambiarEstado(con, carreraId, estado);
            String detalle = describir(c) + (extra == null ? "" : ". " + extra);
            auditoriaDao.registrarUsuario(con, usuarioId, operacion, TABLA, detalle);
            return null;
        });
    }

    /** limpia el formulario, saca espacios, codigo en mayusculas, descripcion vacia queda null */
    static void normalizar(Carrera c) {
        c.setCodigo(Campos.codigo(c.getCodigo()));
        c.setNombre(Campos.limpiar(c.getNombre()));
        c.setDescripcion(Campos.limpiar(c.getDescripcion()));
    }

    /** devuelve errores, lista vacia si esta todo bien, llamar despues de normalizar() */
    static List<String> validar(Carrera c) {
        List<String> errores = new ArrayList<>();
        Campos.obligatorio(errores, c.getCodigo(), "código", LARGO_CODIGO);
        Campos.obligatorio(errores, c.getNombre(), "nombre", LARGO_NOMBRE);
        Integer duracion = c.getDuracionAnios();
        if (duracion == null || duracion < DURACION_MINIMA || duracion > DURACION_MAXIMA) {
            errores.add("La duración tiene que ser un número de años entre " + DURACION_MINIMA
                    + " y " + DURACION_MAXIMA + ".");
        }
        Campos.largo(errores, c.getDescripcion(), "descripción", LARGO_DESCRIPCION);
        return errores;
    }

    private static String describir(Carrera c) {
        return "Carrera " + c.getCarreraId() + " " + c.getCodigo() + " - " + c.getNombre();
    }
}
