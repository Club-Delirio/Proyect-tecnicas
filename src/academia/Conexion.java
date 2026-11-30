package academia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexion a la base de datos MySQL de XAMPP con JDBC (se administra con
 * phpMyAdmin). El driver es mysql-connector-j-9.5.0.jar, en la carpeta lib/.
 *
 * Pasos de JDBC que sigue el proyecto (sesion 14):
 *   1. Cargar el driver con Class.forName.
 *   2. Abrir la conexion con DriverManager.getConnection(url, usuario, clave).
 *   3. Preparar la sentencia SQL (PreparedStatement) y ejecutarla.
 *   4. Procesar los resultados (ResultSet).
 *   5. Cerrar la conexion: los controladores usan try-with-resources, que
 *      cierra la conexion automaticamente aunque ocurra un error (es lo mismo
 *      que cerrarla en un bloque finally).
 *
 * PARA CAMBIAR EL PUERTO O LA CONTRASENA, cambie solo las constantes de abajo.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class Conexion {
    // MySQL de XAMPP: puerto 3306, usuario root sin contrasena
    private static final String URL = "jdbc:mysql://localhost:3306/academia_san_fernando";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    /**
     * Abre una conexion nueva con MySQL. Si el driver no esta en las librerias
     * o MySQL no responde, lanza SQLException con un mensaje claro para que el
     * controlador lo atrape en su try/catch.
     */
    public Connection conectar() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (ClassNotFoundException e) {
            throw new SQLException("no se encontró el conector JDBC de MySQL "
                    + "(agregue lib/mysql-connector-j-9.5.0.jar a las librerías del proyecto)");
        } catch (SQLException e) {
            throw new SQLException("no se pudo conectar a la base de datos academia_san_fernando. "
                    + "Revise que MySQL esté iniciado en XAMPP y que se haya ejecutado el script "
                    + "sql/01_crear_base_datos.sql (" + e.getMessage() + ")");
        }
    }

    // Devuelve true si la base de datos responde; se usa al iniciar el programa
    public boolean probarConexion() {
        try (Connection con = this.conectar()) {
            return con.isValid(3);
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}
