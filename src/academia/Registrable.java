package academia;

/**
 * Interfaz que comparten las clases cuyos objetos se guardan en la base de
 * datos y aparecen en los reportes: Persona (y por herencia Estudiante y
 * Docente), Ciclo (y por herencia CicloRegular y CicloIntensivo), Matricula y
 * Asistencia.
 *
 * Esas clases no tienen una superclase en comun, pero todas saben mostrarse y
 * convertirse en una linea de texto separada por punto y coma. La interfaz
 * declara ese contrato una sola vez; por eso el exportador de reportes
 * (ReporteCSV) puede escribir cualquier lista de objetos
 * Registrable sin saber de que clase son (polimorfismo por interfaz).
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public interface Registrable {

    // Muestra los datos del objeto en consola
    void verDatos();

    // Devuelve el objeto como una linea de texto separada por punto y coma (formato CSV)
    String convertirALinea();
}
