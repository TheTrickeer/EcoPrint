package cl.duoc.ecoprint.database;
import java.sql.Connection;
import java.sql.SQLException;
public class TestConexion {
    public static void main(String[] args) {
        try (Connection conexion = DatabaseConnection.getConnection()) {
            System.out.println("Conexión EcoPrint: " + conexion.getCatalog());
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            System.exit(1);
        }
    }
}
