package academia;

import java.awt.Component;
import java.awt.Image;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Metodos que comparten todas las ventanas (formularios de NetBeans) para no
 * repetirlos en cada una:
 *   - la validacion con los set del modelo (captura sus mensajes "Error: ..."),
 *   - la lectura de numeros y fechas con try/catch,
 *   - el manejo de las tablas (JTable con DefaultTableModel) y de los combos,
 *   - los mensajes al usuario (JOptionPane) con sonido.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class FormularioBase {
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static PrintStream consola;
    private static ByteArrayOutputStream mensajes;

    // ================== VALIDACION CON LOS SET DEL MODELO ==================

    /**
     * Desvia System.out a un buffer para recoger los mensajes que imprimen
     * los set del modelo y los controladores mientras se llena un objeto.
     */
    public static void iniciarValidacion() {
        consola = System.out;
        mensajes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(mensajes, true, StandardCharsets.UTF_8));
    }

    /**
     * Devuelve System.out a la consola, vuelve a escribir alli lo recogido
     * (asi sigue apareciendo en la ventana Output de NetBeans) y retorna solo
     * las lineas de error. Si no hubo errores retorna una cadena vacia.
     */
    public static String terminarValidacion() {
        System.out.flush();
        System.setOut(consola);
        String texto = mensajes.toString(StandardCharsets.UTF_8);
        System.out.print(texto);
        String errores = "";
        String[] lineas = texto.split("\\R");
        for (int i = 0; i < lineas.length; i++) {
            if (lineas[i].startsWith("Error")) {
                errores = errores + lineas[i] + "\n";
            }
        }
        return errores;
    }

    // Lee un numero entero; si no lo es, imprime el error y devuelve -1
    public static int leerEntero(JTextField caja, String campo) {
        try {
            return Integer.parseInt(caja.getText().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: el campo " + campo + " debe ser un número entero");
            return -1;
        }
    }

    // Lee un numero decimal (acepta coma o punto); si no lo es, devuelve -1
    public static double leerDecimal(JTextField caja, String campo) {
        try {
            return Double.parseDouble(caja.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            System.out.println("Error: el campo " + campo + " debe ser un número");
            return -1;
        }
    }

    // Lee una fecha escrita como dd/mm/aaaa; si esta vacia o mal escrita imprime el error y devuelve null
    public static LocalDate leerFecha(JTextField caja, String campo) {
        String texto = caja.getText().trim();
        if (texto.isEmpty()) {
            System.out.println("Error: escriba la fecha de " + campo + " (dd/mm/aaaa)");
            return null;
        }
        try {
            return LocalDate.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            System.out.println("Error: la fecha de " + campo + " no es válida, use el formato dd/mm/aaaa");
            return null;
        }
    }

    // Escribe una fecha en la caja de texto con el formato dd/mm/aaaa
    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FORMATO_FECHA);
    }

    public static String soles(double monto) {
        return "S/ " + String.format("%.2f", monto);
    }

    // ================== TABLAS Y COMBOS ==================

    // Deja la tabla vacia y le pone el ancho a cada columna
    public static DefaultTableModel prepararTabla(JTable tabla, int... anchos) {
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        modelo.setRowCount(0);
        return modelo;
    }

    // Extrae el codigo de un elemento de lista con forma "EST-001 - Nombre"
    public static String codigoDe(Object elemento) {
        if (elemento == null) {
            return "";
        }
        String texto = elemento.toString();
        int guion = texto.indexOf(" - ");
        return guion > 0 ? texto.substring(0, guion) : texto;
    }

    // Despues de recargar un combo, vuelve a dejar elegido lo que estaba elegido
    public static void reseleccionar(JComboBox<String> combo, String codigo) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (codigoDe(combo.getItemAt(i)).equals(codigo)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    public static String texto(JComboBox<String> combo) {
        Object elegido = combo.getSelectedItem();
        return elegido == null ? "" : elegido.toString();
    }

    // ================== MENSAJES AL USUARIO ==================

    public static void mostrarError(Component ventana, String mensaje) {
        Sonido.reproducir("error");
        JOptionPane.showMessageDialog(ventana, "No se pudo completar la operación:\n\n"
                + mensaje.trim().replaceAll("(?m)^Error: ", "• "), "Revise los datos", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarMensaje(Component ventana, String mensaje) {
        Sonido.reproducir("exito");
        JOptionPane.showMessageDialog(ventana, mensaje, "Academia San Fernando", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component ventana, String pregunta) {
        int respuesta = JOptionPane.showConfirmDialog(ventana, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        return respuesta == JOptionPane.YES_OPTION;
    }

    /**
     * Logo de la academia a la medida pedida (cabe en un cuadrado de lado x
     * lado sin deformarse). Todas las ventanas lo leen del mismo archivo,
     * src/academia/logo.png: para cambiar el logo basta reemplazar ese archivo
     * por otra imagen PNG con el mismo nombre.
     */
    public static ImageIcon logo(int lado) {
        ImageIcon original = new ImageIcon(FormularioBase.class.getResource("/academia/logo.png"));
        int ancho = original.getIconWidth(), alto = original.getIconHeight();
        if (ancho <= 0 || alto <= 0) {
            return original;
        }
        double escala = Math.min((double) lado / ancho, (double) lado / alto);
        int w = Math.max(1, (int) Math.round(ancho * escala)), h = Math.max(1, (int) Math.round(alto * escala));
        return new ImageIcon(original.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }
}
