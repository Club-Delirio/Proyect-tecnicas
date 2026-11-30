package academia;

/**
 * Clase abstracta Persona. Tiene los datos que comparten el estudiante, el
 * docente y el apoderado. Obliga a las clases hijas a implementar verDatos()
 * y convertirALinea().
 *
 * En la base de datos es la tabla persona; cada hija tiene su propia tabla
 * (estudiante, docente y apoderado) unida a persona por su id.
 *
 * Implementa la interfaz Registrable: Estudiante, Docente y Apoderado la heredan.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public abstract class Persona implements Registrable {
    // Letras (con tildes y enie) y espacios
    // Letras de cualquier idioma (con tildes, ñ, ü) y espacios
    private static final String SOLO_LETRAS = "[\\p{L} ]+";

    protected String tipo_doc;
    protected String nro_doc;
    protected String nombres;
    protected String ape_paterno;
    protected String ape_materno;
    protected String telefono;

    // Constructor vacio: los datos se ingresan despues con los setters
    public Persona() {
    }

    public Persona(String tipo_doc, String nro_doc, String nombres, String ape_paterno,
            String ape_materno, String telefono) {
        this.setTipo_doc(tipo_doc);
        this.setNro_doc(nro_doc);
        this.setNombres(nombres);
        this.setApe_paterno(ape_paterno);
        this.setApe_materno(ape_materno);
        this.setTelefono(telefono);
    }

    // Metodo abstracto: cada clase hija muestra sus datos a su manera
    public abstract void verDatos();

    // Metodo abstracto: cada clase hija arma su propia linea para el reporte
    public abstract String convertirALinea();

    // Parte de la linea que es igual para todas las personas
    protected String datosComunesEnLinea() {
        return this.tipo_doc + ";" + this.nro_doc + ";" + this.nombres + ";"
                + this.ape_paterno + ";" + this.ape_materno + ";" + this.telefono;
    }

    public String getNombreCompleto() {
        return this.nombres + " " + this.ape_paterno + " " + this.ape_materno;
    }

    // Nombre en formato de nomina: apellidos antes del nombre
    public String getNombreEnNomina() {
        return this.ape_paterno + " " + this.ape_materno + ", " + this.nombres;
    }

    public String getTipo_doc() {
        return tipo_doc;
    }

    // Solo acepta DNI o CE (se guarda en mayusculas)
    public void setTipo_doc(String tipo_doc) {
        if (tipo_doc != null && (tipo_doc.equalsIgnoreCase("DNI") || tipo_doc.equalsIgnoreCase("CE"))) {
            this.tipo_doc = tipo_doc.toUpperCase();
        } else {
            System.out.println("Error: tipo de documento inválido, solo se acepta DNI o CE");
        }
    }

    public String getNro_doc() {
        return nro_doc;
    }

    // DNI = 8 digitos, CE = 9 digitos; exige ingresar antes el tipo de documento
    public void setNro_doc(String nro_doc) {
        if (this.tipo_doc == null) {
            System.out.println("Error: primero debe ingresar el tipo de documento");
            return;
        }
        nro_doc = limpiar(nro_doc).replace(" ", "");
        if (!nro_doc.matches("[0-9]+")) {
            System.out.println("Error: el número de documento solo debe tener dígitos");
        } else if (this.tipo_doc.equals("DNI") && nro_doc.length() != 8) {
            System.out.println("Error: el DNI debe tener 8 dígitos");
        } else if (this.tipo_doc.equals("CE") && nro_doc.length() != 9) {
            System.out.println("Error: el CE debe tener 9 dígitos");
        } else {
            this.nro_doc = nro_doc;
        }
    }

    public String getNombres() {
        return nombres;
    }

    // Solo letras y espacios, minimo 2 caracteres
    public void setNombres(String nombres) {
        String limpio = limpiar(nombres);
        if (limpio.length() >= 2 && limpio.matches(SOLO_LETRAS)) {
            this.nombres = limpio;
        } else {
            System.out.println("Error: los nombres solo deben tener letras (mínimo 2)" + mostrarValor(limpio));
        }
    }

    public String getApe_paterno() {
        return ape_paterno;
    }

    public void setApe_paterno(String ape_paterno) {
        String limpio = limpiar(ape_paterno);
        if (limpio.length() >= 2 && limpio.matches(SOLO_LETRAS)) {
            this.ape_paterno = limpio;
        } else {
            System.out.println("Error: el apellido paterno solo debe tener letras (mínimo 2)" + mostrarValor(limpio));
        }
    }

    public String getApe_materno() {
        return ape_materno;
    }

    public void setApe_materno(String ape_materno) {
        String limpio = limpiar(ape_materno);
        if (limpio.length() >= 2 && limpio.matches(SOLO_LETRAS)) {
            this.ape_materno = limpio;
        } else {
            System.out.println("Error: el apellido materno solo debe tener letras (mínimo 2)" + mostrarValor(limpio));
        }
    }

    public String getTelefono() {
        return telefono;
    }

    // Celular peruano: 9 digitos y empieza con 9
    public void setTelefono(String telefono) {
        telefono = limpiar(telefono).replaceAll("[ -]", ""); // acepta 987 654 321 o 987-654-321
        if (telefono.length() == 9 && telefono.startsWith("9") && telefono.matches("[0-9]+")) {
            this.telefono = telefono;
        } else {
            System.out.println("Error: el teléfono debe tener 9 dígitos y empezar con 9" + mostrarValor(telefono));
        }
    }

    /**
     * Limpia un texto escrito o pegado en la ventana: quita los caracteres
     * que no se ven (espacio duro de Word o de una pagina web, tabuladores,
     * marcas invisibles) y deja un solo espacio entre palabras. Sin esto,
     * "Chuquimango" pegado con un espacio duro al final se rechazaria aunque
     * en la pantalla se vea bien.
     */
    protected static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replaceAll("[\\p{Cc}\\p{Cf}\\p{Z}]", " ").replaceAll(" +", " ").trim();
    }

    // Parte final del mensaje de error con lo que se escribio, para ver que fallo
    private static String mostrarValor(String valor) {
        return valor.isEmpty() ? " (está vacío)" : " (se escribió: " + valor + ", " + valor.length() + " caracteres)";
    }
}
