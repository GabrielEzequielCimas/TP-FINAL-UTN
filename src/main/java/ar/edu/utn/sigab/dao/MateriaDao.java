package ar.edu.utn.sigab.dao;

import ar.edu.utn.sigab.modelo.Materia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MateriaDao {

    private static final String COLUMNAS =
            "SELECT materia_id, codigo, nombre, descripcion, estado FROM materia";

    private static final String SQL_INSERTAR =
            "INSERT INTO materia (codigo, nombre, descripcion) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE materia SET codigo = ?, nombre = ?, descripcion = ? WHERE materia_id = ?";

    private static final String SQL_CAMBIAR_ESTADO =
            "UPDATE materia SET estado = ? WHERE materia_id = ?";

    /**
     * lista las materias ordenadas por nombre
     *
     * @param texto  null trae todo, si no busca en codigo y nombre ignorando mayusculas y tildes
     * @param estado "activa", "inactiva", null trae todas
     */
    public List<Materia> listar(Connection con, String texto, String estado) throws SQLException {
        StringBuilder sql = new StringBuilder(COLUMNAS).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();
        if (texto != null) {
            sql.append(" AND (codigo LIKE ? OR nombre LIKE ?)");
            parametros.add(Filtros.contiene(texto));
            parametros.add(Filtros.contiene(texto));
        }
        if (estado != null) {
            sql.append(" AND estado = ?");
            parametros.add(estado);
        }
        sql.append(" ORDER BY nombre");

        List<Materia> materias = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    materias.add(leer(rs));
                }
            }
        }
        return materias;
    }

    public Optional<Materia> buscarPorId(Connection con, int materiaId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUMNAS + " WHERE materia_id = ?")) {
            ps.setInt(1, materiaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        }
    }

    /** inserta la materia activa, devuelve id generado */
    public int insertar(Connection con, Materia m) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getNombre());
            ps.setString(3, m.getDescripcion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** actualiza datos sin tocar estado, false si la materia no existe */
    public boolean actualizar(Connection con, Materia m) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getNombre());
            ps.setString(3, m.getDescripcion());
            ps.setInt(4, m.getMateriaId());
            return ps.executeUpdate() == 1;
        }
    }

    /** cambia estado a "activa" o "inactiva", false si no existe */
    public boolean cambiarEstado(Connection con, int materiaId, String estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_CAMBIAR_ESTADO)) {
            ps.setString(1, estado);
            ps.setInt(2, materiaId);
            return ps.executeUpdate() == 1;
        }
    }

    private static Materia leer(ResultSet rs) throws SQLException {
        Materia m = new Materia();
        m.setMateriaId(rs.getInt("materia_id"));
        m.setCodigo(rs.getString("codigo"));
        m.setNombre(rs.getString("nombre"));
        m.setDescripcion(rs.getString("descripcion"));
        m.setEstado(rs.getString("estado"));
        return m;
    }
}
