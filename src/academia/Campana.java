package academia;

/**
 * Campana de descuento que configura la administracion (por ejemplo
 * "CAMPANA ESCOLAR" con 10%). La vigente es la ultima que se registro.
 *
 * La matricula copia el nombre y el porcentaje de la campana vigente al
 * crearse: si despues cambia la campana, las matriculas antiguas conservan el
 * descuento con el que se hicieron (dependencia, no asociacion).
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class Campana {
    private String nombre;
    private double descuento;   // porcentaje de 0 a 25

    public Campana() {
    }

    public Campana(String nombre, double descuento) {
        this.setNombre(nombre);
        this.setDescuento(descuento);
    }

    public String getNombre() {
        return nombre;
    }

    // Al menos 3 caracteres; se guarda en mayusculas
    public void setNombre(String nombre) {
        if (nombre != null && nombre.trim().length() >= 3) {
            this.nombre = nombre.trim().toUpperCase();
        } else {
            System.out.println("Error: el nombre de la campaña debe tener al menos 3 caracteres");
        }
    }

    public double getDescuento() {
        return descuento;
    }

    // Descuento permitido: de 0 a 25 por ciento
    public void setDescuento(double descuento) {
        if (descuento >= 0 && descuento <= 25) {
            this.descuento = descuento;
        } else {
            System.out.println("Error: el descuento de la campaña debe estar entre 0 y 25%");
        }
    }

    @Override
    public String toString() {
        return this.nombre + " (" + this.descuento + "%)";
    }
}
