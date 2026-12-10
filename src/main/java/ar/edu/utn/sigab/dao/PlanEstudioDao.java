package ar.edu.utn.sigab.dao;

import ar.edu.utn.sigab.modelo.PlanEstudio;
import ar.edu.utn.sigab.modelo.PlanEstudioMateria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** planes de estudio y sus materias, tablas plan_estudio y plan_estudio_materia */
public class PlanEstudioDao {

    // anio_vigencia + 0 para leer el YEAR como numero, la cantidad cuenta solo materias activas
    private static final String COLUMNAS =
            "SELECT p.plan_estudio_id, p.codigo, p.nombre, p.carrera_id, p.anio_vigencia + 0 AS anio_vigencia, p.estado, "
            + "c.codigo AS carrera_codigo, c.nombre AS carrera_nombre, "
            + "(SELECT COUNT(*) FROM plan_estudio_materia pm "
            + " WHERE pm.plan_estudio_id = p.plan_estudio_id AND pm.estado = 'activo') AS cantidad_materias "
            + "FROM plan_estudio p JOIN carrera c ON c.carrera_id = p.carrera_id";

    private static final String SQL_INSERTAR =
            "INSERT INTO plan_estudio (codigo, nombre, carrera_id, anio_vigencia) VALUES (?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE plan_estudio SET codigo = ?, nombre = ?, carrera_id = ?, anio_vigencia = ? WHERE plan_estudio_id = ?";

    private static final String SQL_CAMBIAR_ESTADO =
            "UPDATE plan_estudio SET estado = ? WHERE plan_estudio_id = ?";

    private static final String SQL_ESTUDIANTES_ACTIVOS =
            "SELECT COUNT(*) FROM estudiante WHERE plan_estudio_id = ? AND estado = 'activo'";

    private static final String COLUMNAS_MATERIA =
            "SELECT pm.plan_estudio_id, pm.materia_id, pm.anio_nivel, pm.estado, m.codigo, m.nombre "
            + "FROM plan_estudio_materia pm JOIN materia m ON m.materia_id = pm.materia_id";

    private static final String SQL_INSERTAR_MATERIA =
            "INSERT INTO plan_estudio_materia (plan_estudio_id, materia_id, anio_nivel) VALUES (?, ?, ?)";

    // si la materia estuvo en el plan y se quito, se vuelve a activar la misma fila
    private static final String SQL_REACTIVAR_MATERIA =
            "UPDATE plan_estudio_materia SET anio_nivel = ?, estado = 'activo', fecha_asignacion = CURRENT_TIMESTAMP "
            + "WHERE plan_estudio_id = ? AND materia_id = ?";

    private static final String SQL_QUITAR_MATERIA =
            "UPDATE plan_estudio_materia SET estado = 'inactivo' WHERE plan_estudio_id = ? AND materia_id = ?";

    // registros de trayectoria de estudiantes del plan en esa materia
    private static final String SQL_REGISTROS_ACADEMICOS =
            "SELECT COUNT(*) FROM trayectoria_academica t JOIN estudiante e ON e.estudiante_id = t.estudiante_id "
            + "WHERE e.plan_estudio_id = ? AND t.materia_id = ?";

    /**
     * lista los planes ordenados por carrera y codigo
     *
     * @param texto     null trae todo, si no busca en codigo y nombre del plan
     * @param carreraId null trae todas las carreras
     * @param estado    "activo", "inactivo", null trae todos
     */
    public List<PlanEstudio> listar(Connection con, String texto, Integer carreraId, String estado) throws SQLException {
        StringBuilder sql = new StringBuilder(COLUMNAS).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (texto != null) {
            sql.append(" AND (p.codigo LIKE ? OR p.nombre LIKE ?)");
            parametros.add(Filtros.contiene(texto));
            parametros.add(Filtros.contiene(texto));
        }
        if (carreraId != null) {
            sql.append(" AND p.carrera_id = ?");
            parametros.add(carreraId);
        }
        if (estado != null) {
            sql.append(" AND p.estado = ?");
            parametros.add(estado);
        }
        sql.append(" ORDER BY c.nombre, p.codigo");

        List<PlanEstudio> planes = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    planes.add(leer(rs));
                }
            }
        }
        return planes;
    }

    public Optional<PlanEstudio> buscarPorId(Connection con, int planEstudioId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUMNAS + " WHERE p.plan_estudio_id = ?")) {
            ps.setInt(1, planEstudioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        }
    }

    /** inserta el plan activo, devuelve id generado */
    public int insertar(Connection con, PlanEstudio p) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getCarreraId());
            ps.setInt(4, p.getAnioVigencia());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** actualiza datos sin tocar estado, false si el plan no existe */
    public boolean actualizar(Connection con, PlanEstudio p) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getCarreraId());
            ps.setInt(4, p.getAnioVigencia());
            ps.setInt(5, p.getPlanEstudioId());
            return ps.executeUpdate() == 1;
        }
    }

    /** cambia estado a "activo" o "inactivo", false si no existe */
    public boolean cambiarEstado(Connection con, int planEstudioId, String estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_CAMBIAR_ESTADO)) {
            ps.setString(1, estado);
            ps.setInt(2, planEstudioId);
            return ps.executeUpdate() == 1;
        }
    }

    public int contarEstudiantesActivos(Connection con, int planEstudioId) throws SQLException {
        return contar(con, SQL_ESTUDIANTES_ACTIVOS, planEstudioId);
    }

    /** materias activas del plan ordenadas por año y nombre */
    public List<PlanEstudioMateria> listarMaterias(Connection con, int planEstudioId) throws SQLException {
        String sql = COLUMNAS_MATERIA + " WHERE pm.plan_estudio_id = ? AND pm.estado = 'activo' ORDER BY pm.anio_nivel, m.nombre";
        List<PlanEstudioMateria> materias = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planEstudioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    materias.add(leerMateria(rs));
                }
            }
        }
        return materias;
    }

    /** la fila de la materia en el plan, activa o no */
    public Optional<PlanEstudioMateria> buscarMateria(Connection con, int planEstudioId, int materiaId) throws SQLException {
        String sql = COLUMNAS_MATERIA + " WHERE pm.plan_estudio_id = ? AND pm.materia_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, planEstudioId);
            ps.setInt(2, materiaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leerMateria(rs)) : Optional.empty();
            }
        }
    }

    public void insertarMateria(Connection con, int planEstudioId, int materiaId, int anioNivel) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_MATERIA)) {
            ps.setInt(1, planEstudioId);
            ps.setInt(2, materiaId);
            ps.setInt(3, anioNivel);
            ps.executeUpdate();
        }
    }

    public void reactivarMateria(Connection con, int planEstudioId, int materiaId, int anioNivel) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_REACTIVAR_MATERIA)) {
            ps.setInt(1, anioNivel);
            ps.setInt(2, planEstudioId);
            ps.setInt(3, materiaId);
            ps.executeUpdate();
        }
    }

    public void quitarMateria(Connection con, int planEstudioId, int materiaId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_QUITAR_MATERIA)) {
            ps.setInt(1, planEstudioId);
            ps.setInt(2, materiaId);
            ps.executeUpdate();
        }
    }

    public int contarRegistrosAcademicos(Connection con, int planEstudioId, int materiaId) throws SQLException {
        return contar(con, SQL_REGISTROS_ACADEMICOS, planEstudioId, materiaId);
    }

    private static int contar(Connection con, String sql, int... parametros) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setInt(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static PlanEstudio leer(ResultSet rs) throws SQLException {
        PlanEstudio p = new PlanEstudio();
        p.setPlanEstudioId(rs.getInt("plan_estudio_id"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setCarreraId(rs.getInt("carrera_id"));
        p.setAnioVigencia(rs.getInt("anio_vigencia"));
        p.setEstado(rs.getString("estado"));
        p.setCarreraCodigo(rs.getString("carrera_codigo"));
        p.setCarreraNombre(rs.getString("carrera_nombre"));
        p.setCantidadMaterias(rs.getInt("cantidad_materias"));
        return p;
    }

    private static PlanEstudioMateria leerMateria(ResultSet rs) throws SQLException {
        PlanEstudioMateria pm = new PlanEstudioMateria();
        pm.setPlanEstudioId(rs.getInt("plan_estudio_id"));
        pm.setMateriaId(rs.getInt("materia_id"));
        pm.setAnioNivel(rs.getInt("anio_nivel"));
        pm.setEstado(rs.getString("estado"));
        pm.setMateriaCodigo(rs.getString("codigo"));
        pm.setMateriaNombre(rs.getString("nombre"));
        return pm;
    }
}
