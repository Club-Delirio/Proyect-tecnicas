package academia;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Exporta un reporte a un archivo CSV que se abre en Excel.
 *
 * Recibe una lista de cualquier clase que implemente Registrable (matriculas,
 * estudiantes, ciclos...) y escribe una linea por objeto con
 * convertirALinea(): polimorfismo por interfaz.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class ReporteCSV {

    /**
     * Escribe el encabezado y una linea por objeto. Devuelve true si se pudo
     * guardar. El archivo lleva BOM UTF-8 para que Excel muestre bien las
     * tildes y la enie.
     */
    // Encabezado del reporte de matriculas (lo usan el menu Archivo y la ventana Reportes)
    public static final String CABECERA_MATRICULAS = "codigo;fecha;cod_estudiante;estudiante;cod_tutor;cod_ciclo;tipo;"
            + "forma_pago;cuotas;campana;desc_campana;precio_final;pagado;saldo";

    public static boolean exportar(ArrayList<? extends Registrable> lista, String encabezado, File archivo) {
        if (archivo == null) {
            return false;
        }
        try (PrintWriter escritor = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            escritor.print('\uFEFF');
            escritor.println(encabezado);
            for (Registrable r : lista) {
                escritor.println(r.convertirALinea());
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error: no se pudo escribir el archivo " + archivo.getName() + ": " + e.getMessage());
            return false;
        }
    }
}
