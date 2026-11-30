package academia;

import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/**
 * Clase principal del sistema de la Academia Preuniversitaria San Fernando.
 *
 * Comprueba la conexion con la base de datos y abre la ventana principal
 * (VentanaPrincipal, un JFrame hecho con el editor de formularios de NetBeans).
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class AcademiaSanFernando {

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("es-PE")); // botones "Sí", "No", "Aceptar" en los mensajes
        // Aspecto Nimbus, el mismo que pone NetBeans en sus formularios
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Aviso: no se pudo aplicar el aspecto Nimbus (" + e.getMessage() + ")");
        }
        Sonido.iniciarJavaFX();
        java.awt.EventQueue.invokeLater(() -> iniciar());
    }

    // Si la base de datos no responde se avisa como solucionarlo y se cierra el programa
    public static VentanaPrincipal iniciar() {
        if (!new Conexion().probarConexion()) {
            String pasos = "1. Abra XAMPP y presione Start en MySQL.\n"
                    + "2. Ejecute el script sql/01_crear_base_datos.sql (y 02_datos_iniciales.sql).\n"
                    + "3. Si su MySQL tiene contraseña u otro puerto, cámbielo en la clase Conexion.\n"
                    + "4. Vuelva a ejecutar el programa.";
            JOptionPane.showMessageDialog(null, "No se pudo conectar a la base de datos academia_san_fernando.\n\n"
                    + pasos, "Sin conexión", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
            return null;
        }
        VentanaPrincipal principal = new VentanaPrincipal();
        principal.setVisible(true);
        principal.abrirInicio();
        return principal;
    }
}
