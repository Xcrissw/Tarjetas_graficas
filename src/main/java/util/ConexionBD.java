package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilidad de conexion a la base de datos relacional (MySQL). Implementa el
 * patron Singleton simple para reusar los parametros de conexion desde toda
 * la capa de acceso a datos (DAO).
 *
 * Usa un usuario de aplicacion dedicado (no root) creado por el script
 * sql/script_bd.sql: tarjetas_user / tarjetas123, con permisos solo sobre la
 * base tienda_tarjetas. Si el equipo usa otro usuario o puerto (por ejemplo
 * en el PC de otro integrante), ajustar URL, USUARIO y PASSWORD aqui.
 */
public final class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/tienda_tarjetas?useSSL=false&serverTimezone=America/Santiago";
    private static final String USUARIO = "tarjetas_user";
    private static final String PASSWORD = "tarjetas123";

    private ConexionBD() {
        // clase utilitaria, no se instancia
    }

    /**
     * Abre y retorna una nueva conexion JDBC a la base de datos.
     * Se abre una conexion por operacion (try-with-resources en el DAO) en
     * vez de mantener una unica conexion compartida, para evitar problemas de
     * concurrencia y conexiones colgadas.
     *
     * @return conexion JDBC lista para usar
     * @throws SQLException si la conexion falla (BD apagada, credenciales
     *                       incorrectas, driver no encontrado, etc.)
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontro el driver JDBC de MySQL en el classpath.", e);
        }
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
