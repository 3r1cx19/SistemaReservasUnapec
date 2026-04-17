package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoRepository {

    /** Retorna lista de {id, nombreCompleto} para ComboBox */
    public List<Object[]> listarParaCombo() throws SQLException {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT id, CONCAT(nombre, ' ', apellido) AS nombre_completo FROM Empleados WHERE estado = 'Activo' ORDER BY apellido";
        try (Connection con = Conexion.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Object[]{ rs.getInt("id"), rs.getString("nombre_completo") });
            }
        }
        return lista;
    }

    public List<Object[]> listarTodos() throws SQLException {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, cargo, email, estado FROM Empleados ORDER BY apellido, nombre";
        try (Connection con = Conexion.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("cargo"),
                    rs.getString("email"),
                    rs.getString("estado")
                });
            }
        }
        return lista;
    }

    public void agregar(String nombre, String apellido, String cargo, String email) throws SQLException {
        String sql = "INSERT INTO Empleados (nombre, apellido, cargo, email, estado) VALUES (?, ?, ?, ?, 'Activo')";
        try (Connection con = Conexion.conectar();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nombre);
            pst.setString(2, apellido);
            pst.setString(3, cargo);
            pst.setString(4, email);
            pst.executeUpdate();
        }
    }

    public void actualizar(int id, String nombre, String apellido, String cargo, String email, String estado) throws SQLException {
        String sql = "UPDATE Empleados SET nombre=?, apellido=?, cargo=?, email=?, estado=? WHERE id=?";
        try (Connection con = Conexion.conectar();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, nombre);
            pst.setString(2, apellido);
            pst.setString(3, cargo);
            pst.setString(4, email);
            pst.setString(5, estado);
            pst.setInt(6, id);
            pst.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "UPDATE Empleados SET estado = 'Inactivo' WHERE id = ?";
        try (Connection con = Conexion.conectar();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }
}
