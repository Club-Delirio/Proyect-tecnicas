package academia;

/**
 * Apoderado del estudiante: el padre, la madre u otro adulto responsable que
 * firma la matricula, paga las cuotas y recibe los avisos de asistencia.
 *
 * HERENCIA: es una Persona (tiene documento, nombres, apellidos y telefono)
 * y agrega el parentesco con el estudiante y un correo de contacto.
 *
 * ASOCIACION con Estudiante: cada estudiante puede tener un apoderado (es
 * obligatorio si es menor de edad) y un mismo apoderado puede estar a cargo
 * de varios estudiantes (por ejemplo, dos hermanos).
 *
 * En la base de datos es la tabla apoderado, unida a persona por su id.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class Apoderado extends Persona {
    // Parentescos que acepta el sistema (los mismos que permite la base de datos)
    public static final String[] PARENTESCOS = {"PADRE", "MADRE", "HERMANO(A)", "ABUELO(A)", "TIO(A)",
        "TUTOR LEGAL", "OTRO"};

    private String parentesco;
    private String correo = ""; // opcional

    public Apoderado() {
    }

    public Apoderado(String tipo_doc, String nro_doc, String nombres, String ape_paterno,
            String ape_materno, String telefono, String parentesco, String correo) {
        super(tipo_doc, nro_doc, nombres, ape_paterno, ape_materno, telefono);
        this.setParentesco(parentesco);
        this.setCorreo(correo);
    }

    public String getParentesco() {
        return parentesco;
    }

    // Solo acepta un parentesco de la lista PARENTESCOS (se guarda en mayusculas)
    public void setParentesco(String parentesco) {
        if (parentesco != null) {
            for (String p : PARENTESCOS) {
                if (p.equalsIgnoreCase(parentesco.trim())) {
                    this.parentesco = p;
                    return;
                }
            }
        }
        System.out.println("Error: elija el parentesco del apoderado (padre, madre, hermano(a), abuelo(a), tío(a), tutor legal u otro)");
    }

    public String getCorreo() {
        return correo;
    }

    // El correo es opcional; si se escribe debe tener la forma usuario@dominio.com
    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            this.correo = "";
        } else if (correo.trim().matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
            this.correo = correo.trim().toLowerCase();
        } else {
            System.out.println("Error: el correo del apoderado no es válido (ejemplo: nombre@gmail.com)");
        }
    }

    // true si se ingresaron (y pasaron la validacion) todos los datos obligatorios
    public boolean estaCompleto() {
        return this.tipo_doc != null && this.nro_doc != null && this.nombres != null
                && this.ape_paterno != null && this.ape_materno != null && this.telefono != null
                && this.parentesco != null;
    }

    // Texto corto para mostrar en la ventana: "MADRE: Ana Pérez Silva (956781234)"
    public String getContacto() {
        return this.parentesco + ": " + this.getNombreCompleto() + " (" + this.telefono + ")";
    }

    @Override
    public void verDatos() {
        System.out.println("APODERADO  Documento: " + this.tipo_doc + " " + this.nro_doc
                + "  Nombre: " + this.getNombreEnNomina() + "  Parentesco: " + this.parentesco);
        System.out.println("   Teléfono: " + this.telefono
                + "  Correo: " + (this.correo.isEmpty() ? "no registra" : this.correo));
    }

    // Linea del reporte: APODERADO;tipo_doc;nro_doc;nombres;ape_pat;ape_mat;telefono;parentesco;correo
    @Override
    public String convertirALinea() {
        return "APODERADO;" + this.datosComunesEnLinea() + ";" + this.parentesco + ";" + this.correo;
    }
}
