package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AulaRepository {

    public List<Object[]> listarTodas() throws SQLException {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT a.id, a.descripcion, a.capacidad, a.cupos_reservados, " +
                     "e.descripcion AS edificio, c.descripcion AS campus, a.estado " +
                     "FROM Aulas a " +
                     "LEFT JOIN Edificios e ON a.id_edificio = e.id " +
                     "LEFT JOIN Campus c ON e.id_campus = c.id " +
                     "ORDER BY a.id";
        try (Connection con = Conexion.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("descripcion"),
                    rs.getInt("capacidad"),
                    rs.getInt("cupos_reservados"),
                    rs.getString("edificio"),
                    rs.getString("campus"),
                    rs.getString("estado")
                });
            }
        }
        return lista;
    }

    /** Retorna lista de {id, descripcion} para ComboBox */
    public List<Object[]> listarParaCombo() throws SQLException {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT id, descripcion FROM Aulas WHERE estado = 'Activo' ORDER BY descripcion";
        try (Connection con = Conexion.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Object[]{ rs.getInt("id"), rs.getString("descripcion") });
            }
        }
        return lista;
    }

    public void agregar(String descripcion, int capacidad, int idEdificio) throws SQLException {
        String sql = "INSERT INTO Aulas (descripcion, capacidad, cupos_reservados, id_edificio, estado) VALUES (?, ?, 0, ?, 'Activo')";
        try (Connection con = Conexion.conectar();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, descripcion);
            pst.setInt(2, capacidad);
            pst.setInt(3, idEdificio);
            pst.executeUpdate();
        }
    }

    public void actualizar(int id, String descripcion, int capacidad, String estado) throws SQLException {
        String sql = "UPDATE Aulas SET descripcion = ?, capacidad = ?, estado = ? WHERE id = ?";
        try (Connection con = Conexion.conectar();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, descripcion);
            pst.setInt(2, capacidad);
            pst.setString(3, estado);
            pst.setInt(4, id);
            pst.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "UPDATE Aulas SET estado = 'Inactivo' WHERE id = ?";
        try (Connection con = Conexion.conectar();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }

    public List<Object[]> listarEdificios() throws SQLException {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT id, descripcion FROM Edificios WHERE estado = 'Activo' ORDER BY descripcion";
        try (Connection con = Conexion.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Object[]{ rs.getInt("id"), rs.getString("descripcion") });
            }
        }
        return lista;
    }
}
