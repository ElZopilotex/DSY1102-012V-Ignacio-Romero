package cl.duoc.dentagest.dentagest.util;

import cl.duoc.dentagest.dentagest.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/dentagest_db?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "809345";

    private ConexionBD() {
    }

    public static Connection getConnection() throws PersistenciaException {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al conectar con la base de datos dentagest_db: " + e.getMessage(), e);
        }
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Advertencia al cerrar conexión JDBC: " + e.getMessage());
            }
        }
    }
}