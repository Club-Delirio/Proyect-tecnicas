package academia;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;

/**
 * Estudiante de la academia. Hereda de Persona y guarda su colegio de
 * procedencia, la carrera a la que postula, su apoderado y los ciclos en los
 * que se matriculo.
 *
 * ASOCIACION con Apoderado: el estudiante conoce a su apoderado (objeto de la
 * clase Apoderado). Es obligatorio si el estudiante es menor de edad.
 *
 * AGREGACION con Ciclo: la lista matriculas guarda ciclos que ya existian
 * (se crean en la ventana de ciclos). Si el estudiante se elimina, los ciclos
 * siguen existiendo.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class Estudiante extends Persona {
    private String codigo;
    private LocalDate fec_nacimiento;
    private String colegio;
    private String carrera_objetivo;
    private Apoderado apoderado; // asociacion: puede ser null si es mayor de edad
    private LocalDate fec_ultima_visita;
    private ArrayList<Ciclo> matriculas = new ArrayList(); // un estudiante lleva varios ciclos

    // Al crear el estudiante su ultima visita es la fecha de hoy
    public Estudiante() {
        this.fec_ultima_visita = LocalDate.now();
    }

    public Estudiante(String tipo_doc, String nro_doc, String nombres, String ape_paterno,
            String ape_materno, String telefono, String codigo, LocalDate fec_nacimiento,
            String colegio, String carrera_objetivo, Apoderado apoderado) {
        super(tipo_doc, nro_doc, nombres, ape_paterno, ape_materno, telefono);
        this.setCodigo(codigo);
        this.setFec_nacimiento(fec_nacimiento);
        this.setColegio(colegio);
        this.setCarrera_objetivo(carrera_objetivo);
        this.setApoderado(apoderado);
        this.fec_ultima_visita = LocalDate.now();
    }

    public String getCodigo() {
        return codigo;
    }

    // Formato EST-000 (EST, guion y 3 digitos)
    public void setCodigo(String codigo) {
        codigo = codigo.trim().toUpperCase();
        if (codigo.length() == 7 && codigo.startsWith("EST-") && codigo.substring(4).matches("[0-9]+")) {
            this.codigo = codigo;
        } else {
            System.out.println("Error: el código debe tener el formato EST-000 (ejemplo EST-001)");
        }
    }

    public LocalDate getFec_nacimiento() {
        return fec_nacimiento;
    }

    // El postulante debe tener entre 14 y 30 anios y no puede nacer en el futuro
    public void setFec_nacimiento(LocalDate fec_nacimiento) {
        if (fec_nacimiento == null) {
            System.out.println("Error: ingrese la fecha de nacimiento");
            return;
        }
        if (fec_nacimiento.isAfter(LocalDate.now())) {
            System.out.println("Error: la fecha de nacimiento no puede ser futura");
            return;
        }
        int anios = Period.between(fec_nacimiento, LocalDate.now()).getYears();
        if (anios < 14 || anios > 30) {
            System.out.println("Error: la edad del postulante debe estar entre 14 y 30 años, usted ingresó " + anios);
        } else {
            this.fec_nacimiento = fec_nacimiento;
        }
    }

    /**
     * Asigna la fecha de nacimiento leida de la base de datos. No vuelve a
     * validar la edad: se valido al registrar y con el tiempo el estudiante
     * puede pasar de 30 anios sin que su registro deje de ser valido.
     */
    public void cargarFec_nacimiento(LocalDate fec_nacimiento) {
        this.fec_nacimiento = fec_nacimiento;
    }

    public int calcularEdad() {
        if (this.fec_nacimiento == null) {
            return 0;
        }
        return Period.between(this.fec_nacimiento, LocalDate.now()).getYears();
    }

    public boolean esMenorDeEdad() {
        return this.calcularEdad() < 18;
    }

    public String getColegio() {
        return colegio;
    }

    public void setColegio(String colegio) {
        if (colegio.trim().length() >= 3) {
            this.colegio = colegio.trim();
        } else {
            System.out.println("Error: el colegio de procedencia debe tener al menos 3 caracteres");
        }
    }

    public String getCarrera_objetivo() {
        return carrera_objetivo;
    }

    public void setCarrera_objetivo(String carrera_objetivo) {
        if (carrera_objetivo.trim().length() >= 3) {
            this.carrera_objetivo = carrera_objetivo.trim();
        } else {
            System.out.println("Error: la carrera objetivo debe tener al menos 3 caracteres");
        }
    }

    public Apoderado getApoderado() {
        return apoderado;
    }

    /**
     * Asigna el apoderado. Reglas: si el postulante es menor de edad el
     * apoderado es obligatorio; el apoderado debe tener sus datos completos y
     * no puede ser el mismo estudiante (mismo documento). Por eso la fecha de
     * nacimiento y el documento se ingresan antes que el apoderado.
     */
    public void setApoderado(Apoderado apoderado) {
        if (apoderado == null) {
            if (this.esMenorDeEdad()) {
                System.out.println("Error: el postulante es menor de edad (" + this.calcularEdad()
                        + " años), registre los datos de su apoderado");
                return;
            }
            this.apoderado = null;
            return;
        }
        if (!apoderado.estaCompleto()) {
            System.out.println("Error: complete los datos del apoderado (documento, nombres, apellidos, teléfono y parentesco)");
            return;
        }
        if (this.nro_doc != null && this.nro_doc.equals(apoderado.getNro_doc())) {
            System.out.println("Error: el apoderado debe ser otra persona (tiene el mismo documento que el estudiante)");
            return;
        }
        this.apoderado = apoderado;
    }

    public boolean tieneApoderado() {
        return this.apoderado != null;
    }

    public LocalDate getFec_ultima_visita() {
        return fec_ultima_visita;
    }

    // Fecha de ultima visita leida de la base de datos
    public void setFec_ultima_visita(LocalDate fec_ultima_visita) {
        this.fec_ultima_visita = fec_ultima_visita;
    }

    // Actualiza la fecha de ultima visita cuando el estudiante vuelve a la academia
    public void registrarVisita() {
        this.fec_ultima_visita = LocalDate.now();
    }

    public ArrayList<Ciclo> getMatriculas() {
        return matriculas;
    }

    // AGREGACION: el ciclo ya existia y solo se agrega al historial del estudiante
    public void agregarMatricula(Ciclo ciclo) {
        this.matriculas.add(ciclo);
    }

    // NUEVO si lleva un solo ciclo (o ninguno), RECURRENTE si ya llevo dos o mas
    public String calcularTipoEstudiante() {
        if (this.matriculas.size() >= 2) {
            return "RECURRENTE";
        }
        return "NUEVO";
    }

    @Override
    public void verDatos() {
        System.out.println("ESTUDIANTE  Código: " + this.codigo + "  Documento: " + this.tipo_doc
                + " " + this.nro_doc + "  Nombre: " + this.getNombreEnNomina());
        System.out.println("   Edad: " + this.calcularEdad() + " años"
                + (this.esMenorDeEdad() ? " (MENOR DE EDAD)" : "")
                + "  Teléfono: " + this.telefono
                + "  Colegio: " + this.colegio
                + "  Postula a: " + this.carrera_objetivo);
        System.out.println("   Apoderado: " + (this.apoderado == null
                ? "no registra" : this.apoderado.getContacto())
                + "  Última visita: " + this.fec_ultima_visita);
        if (this.matriculas.size() > 0) {
            System.out.println("   Sus matrículas son: ");
            for (Ciclo c : this.matriculas) {
                System.out.println("   - " + c.getTipo() + " " + c.getCodigo() + " " + c.getNombre()
                        + "  (" + c.calcularCategoria() + ")");
            }
        } else {
            System.out.println("   No tiene matrículas");
        }
    }

    // Linea del reporte: ESTUDIANTE;tipo_doc;nro_doc;nombres;ape_pat;ape_mat;telefono;codigo;fec_nac;colegio;carrera;doc_apoderado;apoderado;parentesco
    @Override
    public String convertirALinea() {
        return "ESTUDIANTE;" + this.datosComunesEnLinea() + ";" + this.codigo + ";"
                + this.fec_nacimiento + ";" + this.colegio + ";" + this.carrera_objetivo + ";"
                + (this.apoderado == null ? ";;" : this.apoderado.getNro_doc() + ";"
                + this.apoderado.getNombreCompleto() + ";" + this.apoderado.getParentesco());
    }
}
