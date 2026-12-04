package cl.duoc.ecoprint.database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = System.getenv().getOrDefault("ECOPRINT_DB_URL", "jdbc:mysql://localhost:3306/ecoprint?connectTimeout=5000&socketTimeout=10000");
    private static final String USUARIO = System.getenv().getOrDefault("ECOPRINT_DB_USER", "root");
    private static final String CLAVE = System.getenv().getOrDefault("ECOPRINT_DB_PASSWORD", "");
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
    public static void closeConnection(Connection conexion) throws SQLException {
        if (conexion != null) conexion.close();
    }
}
