package ar.edu.utn.sigab.dao;

import ar.edu.utn.sigab.modelo.Carrera;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarreraDao {

    private static final String COLUMNAS =
            "SELECT carrera_id, codigo, nombre, duracion_anios, descripcion, estado FROM carrera";

    private static final String SQL_INSERTAR =
            "INSERT INTO carrera (codigo, nombre, duracion_anios, descripcion) VALUES (?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE carrera SET codigo = ?, nombre = ?, duracion_anios = ?, descripcion = ? WHERE carrera_id = ?";

    private static final String SQL_CAMBIAR_ESTADO =
            "UPDATE carrera SET estado = ? WHERE carrera_id = ?";

    /**
     * lista las carreras ordenadas por nombre
     *
     * @param texto  null trae todo, si no busca en codigo y nombre ignorando mayusculas y tildes
     * @param estado "activa", "inactiva", null trae todas
     */
    public List<Carrera> listar(Connection con, String texto, String estado) throws SQLException {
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

        List<Carrera> carreras = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    carreras.add(leer(rs));
                }
            }
        }
        return carreras;
    }

    public Optional<Carrera> buscarPorId(Connection con, int carreraId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(COLUMNAS + " WHERE carrera_id = ?")) {
            ps.setInt(1, carreraId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(leer(rs)) : Optional.empty();
            }
        }
    }

    /** inserta la carrera activa, devuelve id generado */
    public int insertar(Connection con, Carrera c) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setInt(3, c.getDuracionAnios());
            ps.setString(4, c.getDescripcion());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** actualiza datos sin tocar estado, false si la carrera no existe */
    public boolean actualizar(Connection con, Carrera c) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setInt(3, c.getDuracionAnios());
            ps.setString(4, c.getDescripcion());
            ps.setInt(5, c.getCarreraId());
            return ps.executeUpdate() == 1;
        }
    }

    /** cambia estado a "activa" o "inactiva", false si no existe */
    public boolean cambiarEstado(Connection con, int carreraId, String estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_CAMBIAR_ESTADO)) {
            ps.setString(1, estado);
            ps.setInt(2, carreraId);
            return ps.executeUpdate() == 1;
        }
    }

    private static Carrera leer(ResultSet rs) throws SQLException {
        Carrera c = new Carrera();
        c.setCarreraId(rs.getInt("carrera_id"));
        c.setCodigo(rs.getString("codigo"));
        c.setNombre(rs.getString("nombre"));
        c.setDuracionAnios(rs.getInt("duracion_anios"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setEstado(rs.getString("estado"));
        return c;
    }
}
