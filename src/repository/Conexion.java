package repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL = "jdbc:mysql://localhost:3306/reservas_unapec?useSSL=false&serverTimezone=America/Santo_Domingo&allowPublicKeyRetrieval=true";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "Override02";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver MySQL no encontrado. Verifica que mysql-connector-j esté en el classpath.", e);
        }
    }

    public static Connection conectar() throws SQLException { 
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
