package ar.edu.utn.sigab.dao;

import ar.edu.utn.sigab.modelo.Estudiante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EstudianteDao {

    private static final String COLUMNAS =
            "SELECT e.estudiante_id, e.legajo, e.nombre, e.apellido, e.dni, e.email, e.telefono, "
            + "e.plan_estudio_id, e.estado, p.codigo AS plan_codigo, p.nombre AS plan_nombre, "
            + "c.carrera_id, c.codigo AS carrera_codigo, c.nombre AS carrera_nombre "
            + "FROM estudiante e "
            + "JOIN plan_estudio p ON p.plan_estudio_id = e.plan_estudio_id "
            + "JOIN carrera c ON c.carrera_id = p.carrera_id";

    private static final String SQL_INSERTAR =
            "INSERT INTO estudiante (legajo, nombre, apellido, dni, email, telefono, plan_estudio_id) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    // el legajo no se modifica
    private static final String SQL_ACTUALIZAR =
            "UPDATE estudiante SET nombre = ?, apellido = ?, dni = ?, email = ?, telefono = ?, plan_estudio_id = ? "
            + "WHERE estudiante_id = ?";

    private static final String SQL_CAMBIAR_ESTADO =
            "UPDATE estudiante SET estado = ? WHERE estudiante_id = ?";

    // ultimo numero de legajo del año, for update evita repetidos con dos altas juntas
    private static final String SQL_ULTIMO_LEGAJO =
            "SELECT MAX(CAST(SUBSTRING(legajo, 6) AS UNSIGNED)) FROM estudiante WHERE legajo LIKE ? FOR UPDATE";

    /**
     * lista los estudiantes ordenados por apellido y nombre
     *
     * @param texto     null trae todo, si no busca en legajo, dni, apellido, nombre y email
     * @param carreraId null todas las carreras
     * @param planId    null todos los planes
     * @param estado    "activo", "inactivo", null todos
     */
    public List<Estudiante> listar(Connection con, String texto, Integer carreraId, Integer planId, String estado)
            throws SQLException {
        StringBuilder sql = new StringBuilder(COLUMNAS).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (texto != null) {
            sql.append(" AND (e.legajo LIKE ? OR e.dni LIKE ? OR e.apellido LIKE ? OR e.nombre LIKE ? OR e.email LIKE ?)");
            for (int i = 0; i < 5; i++) {
                parametros.add(Filtros.contiene(texto));
            }
        }
        if (carreraId != null) {
            sql.append(" AND c.carrera_id = ?");
            parametros.add(carreraId);
        }
        if (planId != null) {
            sql.append(" AND e.plan_estudio_id = ?");
            parametros.add(planId);
        }
        if (estado != null) {
            sql.append(" AND e.estado = ?");
            parametros.add(estado);
        }
        sql.append(" ORDER BY e.apellido, e.nombre");

        List<Estudiante> estudiantes = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    estudiantes.add(leer(rs));
                }
            }
        }
        return estudiantes;
    }

    public Optional<Estudiante> buscarPorId(Connection con, int estudianteId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUMNAS + " WHERE e.estudiante_id = ?")) {
            ps.setInt(1, estudianteId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        }
    }

    /** proximo legajo del año, formato 2026-0001 */
    public String siguienteLegajo(Connection con, int anio) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ULTIMO_LEGAJO)) {
            ps.setString(1, anio + "-%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int ultimo = rs.getInt(1);
                return String.format("%d-%04d", anio, ultimo + 1);
            }
        }
    }

    /** inserta el estudiante activo con su legajo ya asignado, devuelve id generado */
    public int insertar(Connection con, Estudiante e) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getLegajo());
            ps.setString(2, e.getNombre());
            ps.setString(3, e.getApellido());
            ps.setString(4, e.getDni());
            ps.setString(5, e.getEmail());
            ps.setString(6, e.getTelefono());
            ps.setInt(7, e.getPlanEstudioId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** actualiza datos sin tocar legajo ni estado, false si no existe */
    public boolean actualizar(Connection con, Estudiante e) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellido());
            ps.setString(3, e.getDni());
            ps.setString(4, e.getEmail());
            ps.setString(5, e.getTelefono());
            ps.setInt(6, e.getPlanEstudioId());
            ps.setInt(7, e.getEstudianteId());
            return ps.executeUpdate() == 1;
        }
    }

    /** cambia estado a "activo" o "inactivo", false si no existe */
    public boolean cambiarEstado(Connection con, int estudianteId, String estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_CAMBIAR_ESTADO)) {
            ps.setString(1, estado);
            ps.setInt(2, estudianteId);
            return ps.executeUpdate() == 1;
        }
    }

    private static Estudiante leer(ResultSet rs) throws SQLException {
        Estudiante e = new Estudiante();
        e.setEstudianteId(rs.getInt("estudiante_id"));
        e.setLegajo(rs.getString("legajo"));
        e.setNombre(rs.getString("nombre"));
        e.setApellido(rs.getString("apellido"));
        e.setDni(rs.getString("dni"));
        e.setEmail(rs.getString("email"));
        e.setTelefono(rs.getString("telefono"));
        e.setPlanEstudioId(rs.getInt("plan_estudio_id"));
        e.setEstado(rs.getString("estado"));
        e.setPlanCodigo(rs.getString("plan_codigo"));
        e.setPlanNombre(rs.getString("plan_nombre"));
        e.setCarreraId(rs.getInt("carrera_id"));
        e.setCarreraCodigo(rs.getString("carrera_codigo"));
        e.setCarreraNombre(rs.getString("carrera_nombre"));
        return e;
    }
}
