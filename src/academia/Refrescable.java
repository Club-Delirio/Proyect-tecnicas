package academia;

/**
 * Interfaz que implementan las ventanas internas (JInternalFrame) que leen
 * datos de la base de datos. Despues de cada cambio la ventana principal
 * recorre las ventanas abiertas y llama a refrescar() de cada una
 * (polimorfismo por interfaz).
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public interface Refrescable {

    // Vuelve a cargar desde la base de datos las tablas y listas de la ventana
    void refrescar();
}
