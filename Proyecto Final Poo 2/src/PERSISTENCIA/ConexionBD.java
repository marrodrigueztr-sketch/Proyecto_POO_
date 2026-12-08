package PERSISTENCIA;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administra la conexión JDBC a MySQL.
 * Cambia URL, USER y PASSWORD según tu instalación local.
 *
 * @author Grupo 1
 */
public final class ConexionBD {

    // ------------------------------------------------------------------ //
    //  CONFIGURACIÓN — ajusta estos tres valores si es necesario          //
    // ------------------------------------------------------------------ //
    private static final String URL      = "jdbc:mysql://localhost:3306/erp_poo2?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "root";
    // ------------------------------------------------------------------ //

    private ConexionBD() { }

    /**
     * Abre y devuelve una nueva conexión a la base de datos.
     * El llamador es responsable de cerrarla (try-with-resources).
     *
     * @return Connection lista para usar
     * @throws SQLException si el driver no está en el classpath o las
     *         credenciales / URL son incorrectas
     */
    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Verifica si la base de datos es alcanzable.
     *
     * @return true si la conexión abre y cierra sin error
     */
    public static boolean probarConexion() {
        try (Connection c = obtener()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            System.err.println("No se pudo conectar a MySQL: " + e.getMessage());
            return false;
        }
    }
}
