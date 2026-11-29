package ar.edu.utn.sigab.dao;

import ar.edu.utn.sigab.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class UsuarioDao {

    private static final String SQL_ACTIVO_POR_NOMBRE_USUARIO =
            "SELECT u.usuario_id, u.legajo, u.nombre, u.apellido, u.email, u.nombre_usuario, "
            + "u.password_hash, u.rol_id, r.nombre AS rol_nombre "
            + "FROM usuario u JOIN rol r ON r.rol_id = u.rol_id "
            + "WHERE u.nombre_usuario = ? AND u.estado = 'activo' AND r.estado = 'activo'";

    private static final String SQL_PERMISOS_DEL_ROL =
            "SELECT p.nombre FROM rol_permiso rp JOIN permiso p ON p.permiso_id = rp.permiso_id "
            + "WHERE rp.rol_id = ? AND rp.estado = 'activo' AND p.estado = 'activo'";

    /** Busca el usuario por su nombre de usuario. Si él o su rol están inactivos, es como si no existiera. */
    public Optional<Usuario> buscarActivo(Connection con, String nombreUsuario) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTIVO_POR_NOMBRE_USUARIO)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Usuario u = new Usuario();
                u.setUsuarioId(rs.getInt("usuario_id"));
                u.setLegajo(rs.getString("legajo"));
                u.setNombre(rs.getString("nombre"));
                u.setApellido(rs.getString("apellido"));
                u.setEmail(rs.getString("email"));
                u.setNombreUsuario(rs.getString("nombre_usuario"));
                u.setPasswordHash(rs.getString("password_hash"));
                u.setRolId(rs.getInt("rol_id"));
                u.setRolNombre(rs.getString("rol_nombre"));
                return Optional.of(u);
            }
        }
    }

    /** Nombres de los permisos activos asignados al rol (por ejemplo "USUARIOS_ADMINISTRAR"). */
    public Set<String> permisosDelRol(Connection con, int rolId) throws SQLException {
        Set<String> permisos = new HashSet<>();
        try (PreparedStatement ps = con.prepareStatement(SQL_PERMISOS_DEL_ROL)) {
            ps.setInt(1, rolId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    permisos.add(rs.getString(1));
                }
            }
        }
        return permisos;
    }
}
