package repository;

import model.Reservacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio para operaciones de Reservaciones.
 * Centraliza toda la lógica SQL y maneja transacciones correctamente.
 */
public class ReservacionRepository {

    /**
     * Registra una reservación de forma atómica:
     * valida disponibilidad, inserta la reserva y actualiza cupos
     * dentro de una sola transacción para evitar race conditions.
     *
     * @return el número de reservación generado, o -1 si el aula no tiene cupo.
     * @throws SQLException si ocurre un error de base de datos.
     */
    public int registrarReservacion(Reservacion r) throws SQLException {
        String sqlValidar = "SELECT capacidad, cupos_reservados FROM Aulas WHERE id = ? FOR UPDATE";
        String sqlInsertar = "INSERT INTO Reservaciones (id_empleado, id_aula, id_usuario, fecha, horas, comentario, estado) " +
                             "VALUES (?, ?, ?, ?, ?, ?, 'Activa')";
        String sqlActualizarCupos = "UPDATE Aulas SET cupos_reservados = cupos_reservados + 1 WHERE id = ?";

        try (Connection con = Conexion.conectar()) {
            con.setAutoCommit(false); // Inicio de transacción

            try {
                // 1. Bloquear y validar el aula (FOR UPDATE evita race condition)
                try (PreparedStatement pstVal = con.prepareStatement(sqlValidar)) {
                    pstVal.setInt(1, r.getIdAula());
                    ResultSet rs = pstVal.executeQuery();
                    if (!rs.next()) {
                        con.rollback();
                        throw new SQLException("El aula con ID " + r.getIdAula() + " no existe.");
                    }
                    int capacidad = rs.getInt("capacidad");
                    int cupos = rs.getInt("cupos_reservados");
                    if (cupos >= capacidad) {
                        con.rollback();
                        return -1; // Sin disponibilidad
                    }
                }

                // 2. Insertar la reservación
                int noReservacion;
                try (PreparedStatement pstIns = con.prepareStatement(sqlInsertar, Statement.RETURN_GENERATED_KEYS)) {
                    pstIns.setInt(1, r.getIdEmpleado());
                    pstIns.setInt(2, r.getIdAula());
                    pstIns.setInt(3, r.getIdUsuario());
                    pstIns.setDate(4, new java.sql.Date(r.getFecha().getTime()));
                    pstIns.setInt(5, r.getCantHoras());
                    pstIns.setString(6, r.getComentario());
                    pstIns.executeUpdate();

                    ResultSet keys = pstIns.getGeneratedKeys();
                    keys.next();
                    noReservacion = keys.getInt(1);
                }

                // 3. Actualizar cupos del aula
                try (PreparedStatement pstUpd = con.prepareStatement(sqlActualizarCupos)) {
                    pstUpd.setInt(1, r.getIdAula());
                    pstUpd.executeUpdate();
                }

                con.commit(); // Confirmar todo
                return noReservacion;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Cancela una reservación y libera el cupo del aula, de forma atómica.
     */
    public void cancelarReservacion(int noReservacion) throws SQLException {
        String sqlGetAula = "SELECT id_aula FROM Reservaciones WHERE no_reservacion = ? AND estado = 'Activa'";
        String sqlCancelar = "UPDATE Reservaciones SET estado = 'Cancelada' WHERE no_reservacion = ?";
        String sqlLiberarCupo = "UPDATE Aulas SET cupos_reservados = cupos_reservados - 1 WHERE id = ? AND cupos_reservados > 0";

        try (Connection con = Conexion.conectar()) {
            con.setAutoCommit(false);
            try {
                int idAula;
                try (PreparedStatement pst = con.prepareStatement(sqlGetAula)) {
                    pst.setInt(1, noReservacion);
                    ResultSet rs = pst.executeQuery();
                    if (!rs.next()) {
                        con.rollback();
                        throw new SQLException("Reservación no encontrada o ya está cancelada.");
                    }
                    idAula = rs.getInt("id_aula");
                }

                try (PreparedStatement pst = con.prepareStatement(sqlCancelar)) {
                    pst.setInt(1, noReservacion);
                    pst.executeUpdate();
                }

                try (PreparedStatement pst = con.prepareStatement(sqlLiberarCupo)) {
                    pst.setInt(1, idAula);
                    pst.executeUpdate();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Trae todas las reservaciones. */
    public List<Object[]> listarTodas() throws SQLException {
        return listarConFiltro(null, null, -1);
    }

    /** Trae reservaciones filtradas por rango de fechas. */
    public List<Object[]> listarPorFechas(String fechaInicio, String fechaFin) throws SQLException {
        return listarConFiltro(fechaInicio, fechaFin, -1);
    }

    /** Trae reservaciones filtradas por aula. */
    public List<Object[]> listarPorAula(int idAula) throws SQLException {
        return listarConFiltro(null, null, idAula);
    }

    private List<Object[]> listarConFiltro(String fechaInicio, String fechaFin, int idAula) throws SQLException {
        List<Object[]> filas = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT r.no_reservacion, " +
            "CONCAT(e.nombre, ' ', e.apellido) AS empleado, " +
            "a.descripcion AS aula, " +
            "CONCAT(u.nombre, ' ', u.apellido) AS usuario, " +
            "r.fecha, r.horas, r.comentario, r.estado " +
            "FROM Reservaciones r " +
            "LEFT JOIN Empleados e ON r.id_empleado = e.id " +
            "LEFT JOIN Aulas a ON r.id_aula = a.id " +
            "LEFT JOIN Usuarios u ON r.id_usuario = u.id " +
            "WHERE 1=1"
        );

        if (fechaInicio != null && fechaFin != null) sql.append(" AND r.fecha BETWEEN ? AND ?");
        if (idAula > 0) sql.append(" AND r.id_aula = ?");
        sql.append(" ORDER BY r.no_reservacion DESC");

        try (Connection con = Conexion.conectar();
             PreparedStatement pst = con.prepareStatement(sql.toString())) {

            int idx = 1;
            if (fechaInicio != null && fechaFin != null) {
                pst.setString(idx++, fechaInicio);
                pst.setString(idx++, fechaFin);
            }
            if (idAula > 0) pst.setInt(idx, idAula);

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                filas.add(new Object[]{
                    rs.getInt("no_reservacion"),
                    rs.getString("empleado"),
                    rs.getString("aula"),
                    rs.getString("usuario"),
                    rs.getDate("fecha"),
                    rs.getInt("horas"),
                    rs.getString("comentario"),
                    rs.getString("estado")
                });
            }
        }
        return filas;
    }
}
