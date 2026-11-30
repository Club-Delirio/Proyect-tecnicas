package academia;

import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana de estudiantes: buscar por documento, registrar, modificar,
 * eliminar y ver el historial de ciclos de cada estudiante. Tiene una
 * seccion con los datos del apoderado (clase Apoderado), que se guarda junto
 * con el estudiante.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class FrmEstudiantes extends javax.swing.JInternalFrame implements Refrescable {
    private VentanaPrincipal principal;
    private ArrayList<Estudiante> filas = new ArrayList<>(); // el estudiante de cada fila de la tabla
    private Estudiante seleccionado; // el que se esta modificando (null = nuevo)

    public FrmEstudiantes(VentanaPrincipal principal) {
        this.principal = principal;
        initComponents();
        FormularioBase.prepararTabla(tblEstudiantes, 70, 100, 183, 40, 140, 52, 92, 90);
        // Evento: al elegir una fila se carga en la ficha
        tblEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblEstudiantes.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                this.cargarEnFicha(filas.get(fila));
            }
        });
    }

    @Override
    public void refrescar() {
        String codigo = this.seleccionado == null ? null : this.seleccionado.getCodigo();
        DefaultTableModel modelo = (DefaultTableModel) tblEstudiantes.getModel();
        modelo.setRowCount(0);
        filas.clear();
        // Consulta con LIKE: codigo, documento, nombre o apellido
        for (Estudiante e : principal.getPersonas().listarEstudiantes(txtFiltro.getText())) {
            filas.add(e);
            modelo.addRow(new Object[]{e.getCodigo(), e.getTipo_doc() + " " + e.getNro_doc(), e.getNombreEnNomina(),
                e.calcularEdad(), e.getCarrera_objetivo(), e.getMatriculas().size(), e.calcularTipoEstudiante(),
                e.getFec_ultima_visita()});
        }
        if (codigo != null) {
            this.seleccionarFila(codigo);
        }
    }

    // Evento: cada vez que se escribe en Buscar se filtra la tabla
    private void filtrar() {
        this.refrescar();
    }

    /**
     * Busca por documento. Si ya existe no se vuelve a registrar: se
     * actualiza su ultima visita y se selecciona en la tabla.
     */
    private void buscar() {
        String documento = txtDocumento.getText().trim();
        Persona encontrada = principal.getPersonas().buscarPorDocumento(documento);
        if (encontrada == null) {
            FormularioBase.mostrarMensaje(this, "El documento " + documento
                    + " no está registrado.\nComplete la ficha para registrarlo.");
            return;
        }
        if (encontrada instanceof Estudiante) {
            Estudiante existente = (Estudiante) encontrada; // downcasting
            principal.getPersonas().registrarVisita(existente.getCodigo());
            txtFiltro.setText("");
            principal.refrescarTodo();
            this.seleccionarFila(existente.getCodigo());
            FormularioBase.mostrarMensaje(this, "El estudiante ya está registrado: " + existente.getNombreCompleto()
                    + " (" + existente.getCodigo() + ").\nNo se vuelve a registrar; se actualizó su última visita.");
        } else {
            // Polimorfismo: la persona encontrada puede ser un Docente o un Apoderado
            String tipo = encontrada instanceof Docente ? "un docente" : "un apoderado";
            FormularioBase.mostrarError(this, "Error: el documento " + documento + " pertenece a " + tipo
                    + " (" + encontrada.getNombreCompleto() + ")");
        }
    }

    /**
     * Busca al apoderado por su documento. Si ya esta registrado (por ejemplo,
     * es el padre de otro estudiante) llena sus datos para reutilizarlo.
     */
    private void buscarApoderado() {
        String documento = txtApoDocumento.getText().trim();
        Apoderado a = principal.getPersonas().buscarApoderado(documento);
        if (a == null) {
            Persona otra = principal.getPersonas().buscarPorDocumento(documento);
            if (otra != null) {
                String tipo = otra instanceof Estudiante ? "un estudiante" : "un docente";
                FormularioBase.mostrarError(this, "Error: el documento " + documento + " pertenece a " + tipo
                        + " (" + otra.getNombreCompleto() + "); el apoderado debe ser otra persona");
                return;
            }
            FormularioBase.mostrarMensaje(this, "El apoderado con documento " + documento + " no está registrado.\n"
                    + "Complete sus datos: se guardará junto con el estudiante.");
            return;
        }
        this.cargarApoderado(a);
        String estudiantes = "";
        for (Estudiante e : principal.getPersonas().listarEstudiantesDeApoderado(documento)) {
            estudiantes = estudiantes + "\n   • " + e.getCodigo() + " — " + e.getNombreCompleto();
        }
        FormularioBase.mostrarMensaje(this, "Apoderado encontrado: " + a.getContacto()
                + "\nYa es apoderado de:" + estudiantes
                + "\nSi corrige sus datos, el cambio vale para todos sus estudiantes.");
    }

    private void registrar() {
        if (principal.getPersonas().buscarPorDocumento(txtDocumento.getText().trim()) != null) {
            this.buscar(); // no se duplica
            return;
        }
        Estudiante e = this.leerFicha(txtCodigo.getText());
        if (e == null) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean agregado = principal.getPersonas().agregarEstudiante(e); // tambien se puede ver como Persona (upcasting)
        String errores = FormularioBase.terminarValidacion();
        if (!agregado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Estudiante " + e.getCodigo() + " registrado: " + e.getNombreCompleto()
                + "\nEdad: " + e.calcularEdad() + " años" + (e.esMenorDeEdad() ? " (menor de edad)" : "")
                + "\nApoderado: " + (e.tieneApoderado() ? e.getApoderado().getContacto() : "no registra"));
        this.limpiar();
        principal.refrescarTodo();
    }

    private void modificar() {
        if (this.seleccionado == null) {
            FormularioBase.mostrarError(this, "Error: seleccione en la tabla al estudiante que desea modificar");
            return;
        }
        Estudiante e = this.leerFicha(this.seleccionado.getCodigo());
        if (e == null) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean modificado = principal.getPersonas().modificarEstudiante(e);
        String errores = FormularioBase.terminarValidacion();
        if (!modificado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Se modificaron los datos de " + e.getCodigo() + " - " + e.getNombreCompleto());
        principal.refrescarTodo();
    }

    private void eliminar() {
        if (this.seleccionado == null) {
            FormularioBase.mostrarError(this, "Error: seleccione en la tabla al estudiante que desea eliminar");
            return;
        }
        Estudiante e = this.seleccionado;
        if (!FormularioBase.confirmar(this, "¿Eliminar al estudiante " + e.getCodigo() + " - " + e.getNombreCompleto()
                + "?\nSe borrará de la base de datos y no se puede deshacer.")) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean eliminado = principal.getPersonas().eliminarEstudiante(e.getCodigo());
        String errores = FormularioBase.terminarValidacion();
        if (!eliminado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Estudiante " + e.getCodigo() + " eliminado.");
        this.limpiar();
        principal.refrescarTodo();
    }

    /**
     * Crea un Estudiante con lo escrito en la ficha. Cada set valida su dato;
     * si hubo errores los muestra todos juntos y devuelve null.
     */
    private Estudiante leerFicha(String codigo) {
        Estudiante e = new Estudiante();
        FormularioBase.iniciarValidacion();
        e.setTipo_doc(FormularioBase.texto(cboTipoDoc));
        e.setNro_doc(txtDocumento.getText().trim());
        e.setCodigo(codigo);
        e.setNombres(txtNombres.getText());
        e.setApe_paterno(txtPaterno.getText());
        e.setApe_materno(txtMaterno.getText());
        e.setTelefono(txtTelefono.getText().trim());
        LocalDate nacimiento = FormularioBase.leerFecha(txtNacimiento, "nacimiento");
        if (nacimiento != null) {
            e.setFec_nacimiento(nacimiento);
        }
        e.setColegio(txtColegio.getText());
        e.setCarrera_objetivo(txtCarrera.getText());
        String errores = FormularioBase.terminarValidacion();
        // Datos del apoderado: sus errores se muestran con el prefijo "Apoderado"
        FormularioBase.iniciarValidacion();
        Apoderado apoderado = this.leerApoderado();
        String erroresApoderado = FormularioBase.terminarValidacion();
        if (erroresApoderado.length() > 0) {
            errores = errores + erroresApoderado.replace("Error: ", "Error: Apoderado — ");
        } else if (e.getFec_nacimiento() != null) { // la regla del apoderado depende de la edad
            FormularioBase.iniciarValidacion();
            e.setApoderado(apoderado);
            errores = errores + FormularioBase.terminarValidacion();
        }
        if (errores.length() > 0) {
            FormularioBase.mostrarError(this, errores);
            return null;
        }
        return e;
    }

    /**
     * Crea el Apoderado con lo escrito en su seccion. Si la seccion esta
     * vacia devuelve null (el estudiante no tiene apoderado). Cada set valida
     * su dato, igual que en el estudiante.
     */
    private Apoderado leerApoderado() {
        boolean vacia = txtApoDocumento.getText().trim().isEmpty() && txtApoNombres.getText().trim().isEmpty()
                && txtApoPaterno.getText().trim().isEmpty() && txtApoMaterno.getText().trim().isEmpty()
                && txtApoTelefono.getText().trim().isEmpty() && txtApoCorreo.getText().trim().isEmpty();
        if (vacia) {
            return null;
        }
        Apoderado a = new Apoderado();
        a.setTipo_doc(FormularioBase.texto(cboApoTipoDoc));
        a.setNro_doc(txtApoDocumento.getText().trim());
        a.setNombres(txtApoNombres.getText());
        a.setApe_paterno(txtApoPaterno.getText());
        a.setApe_materno(txtApoMaterno.getText());
        a.setTelefono(txtApoTelefono.getText().trim());
        a.setParentesco(FormularioBase.texto(cboParentesco));
        a.setCorreo(txtApoCorreo.getText());
        return a;
    }

    private void cargarApoderado(Apoderado a) {
        if (a == null) {
            this.limpiarApoderado();
            return;
        }
        cboApoTipoDoc.setSelectedItem(a.getTipo_doc());
        txtApoDocumento.setText(a.getNro_doc());
        txtApoNombres.setText(a.getNombres());
        txtApoPaterno.setText(a.getApe_paterno());
        txtApoMaterno.setText(a.getApe_materno());
        txtApoTelefono.setText(a.getTelefono());
        cboParentesco.setSelectedItem(a.getParentesco());
        txtApoCorreo.setText(a.getCorreo());
    }

    private void limpiarApoderado() {
        cboApoTipoDoc.setSelectedIndex(0);
        txtApoDocumento.setText("");
        txtApoNombres.setText("");
        txtApoPaterno.setText("");
        txtApoMaterno.setText("");
        txtApoTelefono.setText("");
        cboParentesco.setSelectedIndex(0);
        txtApoCorreo.setText("");
    }

    // Pasa los datos del estudiante elegido a la ficha y activa Modificar y Eliminar
    private void cargarEnFicha(Estudiante e) {
        this.seleccionado = e;
        cboTipoDoc.setSelectedItem(e.getTipo_doc());
        txtDocumento.setText(e.getNro_doc());
        txtCodigo.setText(e.getCodigo());
        txtCodigo.setEnabled(false);
        txtNombres.setText(e.getNombres());
        txtPaterno.setText(e.getApe_paterno());
        txtMaterno.setText(e.getApe_materno());
        txtTelefono.setText(e.getTelefono());
        txtNacimiento.setText(FormularioBase.fecha(e.getFec_nacimiento()));
        txtColegio.setText(e.getColegio());
        txtCarrera.setText(e.getCarrera_objetivo());
        this.cargarApoderado(e.getApoderado());
        btnModificar.setEnabled(true);
        btnEliminar.setEnabled(true);
        lblModo.setText("Editando a " + e.getCodigo() + " — " + e.getNombreCompleto());
        this.mostrarHistorial(e);
    }

    // Historial de ciclos del estudiante (agregacion Estudiante -> Ciclo)
    private void mostrarHistorial(Estudiante e) {
        String texto = e.getNombreCompleto() + " (" + e.getCodigo() + ") — " + e.calcularTipoEstudiante()
                + " — " + e.getMatriculas().size() + " ciclo(s) — Apoderado: "
                + (e.tieneApoderado() ? e.getApoderado().getContacto() : "no registra") + "\n";
        for (int i = 0; i < e.getMatriculas().size(); i++) {
            Ciclo c = e.getMatriculas().get(i);
            texto = texto + "  " + (i + 1) + ". " + c.getCodigo() + "  " + c.getNombre() + "  ("
                    + c.getTipo() + ", " + c.getModalidad() + ")\n";
        }
        if (e.getMatriculas().isEmpty()) {
            texto = texto + "  Todavía no tiene matrículas.";
        }
        txaHistorial.setText(texto);
        txaHistorial.setCaretPosition(0);
    }

    private void seleccionarFila(String codigo) {
        for (int i = 0; i < filas.size(); i++) {
            if (filas.get(i).getCodigo().equals(codigo)) {
                tblEstudiantes.setRowSelectionInterval(i, i);
                tblEstudiantes.scrollRectToVisible(tblEstudiantes.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private void limpiar() {
        this.seleccionado = null;
        tblEstudiantes.clearSelection();
        cboTipoDoc.setSelectedIndex(0);
        txtDocumento.setText("");
        txtCodigo.setText("");
        txtCodigo.setEnabled(true);
        txtNombres.setText("");
        txtPaterno.setText("");
        txtMaterno.setText("");
        txtTelefono.setText("");
        txtNacimiento.setText("");
        txtColegio.setText("");
        txtCarrera.setText("");
        this.limpiarApoderado();
        txaHistorial.setText("");
        btnModificar.setEnabled(false);
        btnEliminar.setEnabled(false);
        lblModo.setText("Nuevo estudiante");
        txtDocumento.requestFocus();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        lblModo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cboTipoDoc = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtDocumento = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtPaterno = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtMaterno = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtNacimiento = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtColegio = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtCarrera = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtFiltro = new javax.swing.JTextField();
        scrEstudiantes = new javax.swing.JScrollPane();
        tblEstudiantes = new javax.swing.JTable();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        cboApoTipoDoc = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        txtApoDocumento = new javax.swing.JTextField();
        btnBuscarApoderado = new javax.swing.JButton();
        jLabel18 = new javax.swing.JLabel();
        txtApoNombres = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        cboParentesco = new javax.swing.JComboBox<>();
        jLabel20 = new javax.swing.JLabel();
        txtApoPaterno = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        txtApoTelefono = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        txtApoMaterno = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        txtApoCorreo = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        scrHistorial = new javax.swing.JScrollPane();
        txaHistorial = new javax.swing.JTextArea();
        jLabel25 = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setTitle("Estudiantes");
        getContentPane().setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(31, 56, 100));
        jLabel1.setText("Ficha del estudiante");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(20, 10, 182, 24);

        lblModo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblModo.setForeground(new java.awt.Color(27, 120, 60));
        lblModo.setText("Nuevo estudiante");
        getContentPane().add(lblModo);
        lblModo.setBounds(20, 38, 385, 22);

        jLabel2.setText("Tipo de documento");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(20, 70, 145, 22);

        cboTipoDoc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "DNI", "CE" }));
        getContentPane().add(cboTipoDoc);
        cboTipoDoc.setBounds(170, 68, 90, 26);

        jLabel3.setText("N° de documento");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(20, 106, 145, 22);

        txtDocumento.setToolTipText("8 dígitos (DNI) o 9 (CE)");
        getContentPane().add(txtDocumento);
        txtDocumento.setBounds(170, 104, 150, 26);

        jLabel4.setText("Código");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(20, 142, 145, 22);

        txtCodigo.setToolTipText("EST-000");
        getContentPane().add(txtCodigo);
        txtCodigo.setBounds(170, 140, 235, 26);

        jLabel5.setText("Nombres");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(20, 178, 145, 22);

        getContentPane().add(txtNombres);
        txtNombres.setBounds(170, 176, 235, 26);

        jLabel6.setText("Apellido paterno");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(20, 214, 145, 22);

        getContentPane().add(txtPaterno);
        txtPaterno.setBounds(170, 212, 235, 26);

        jLabel7.setText("Apellido materno");
        getContentPane().add(jLabel7);
        jLabel7.setBounds(20, 250, 145, 22);

        getContentPane().add(txtMaterno);
        txtMaterno.setBounds(170, 248, 235, 26);

        jLabel8.setText("Teléfono");
        getContentPane().add(jLabel8);
        jLabel8.setBounds(20, 286, 145, 22);

        txtTelefono.setToolTipText("9 dígitos, empieza con 9");
        getContentPane().add(txtTelefono);
        txtTelefono.setBounds(170, 284, 235, 26);

        jLabel9.setText("Fecha nacimiento");
        getContentPane().add(jLabel9);
        jLabel9.setBounds(20, 322, 145, 22);

        txtNacimiento.setToolTipText("dd/mm/aaaa");
        getContentPane().add(txtNacimiento);
        txtNacimiento.setBounds(170, 320, 235, 26);

        jLabel10.setText("Colegio");
        getContentPane().add(jLabel10);
        jLabel10.setBounds(20, 358, 145, 22);

        getContentPane().add(txtColegio);
        txtColegio.setBounds(170, 356, 235, 26);

        jLabel11.setText("Carrera objetivo");
        getContentPane().add(jLabel11);
        jLabel11.setBounds(20, 394, 145, 22);

        getContentPane().add(txtCarrera);
        txtCarrera.setBounds(170, 392, 235, 26);

        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });
        getContentPane().add(btnBuscar);
        btnBuscar.setBounds(330, 104, 75, 28);

        btnRegistrar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRegistrar.setForeground(new java.awt.Color(31, 56, 100));
        btnRegistrar.setText("Registrar");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        getContentPane().add(btnRegistrar);
        btnRegistrar.setBounds(20, 480, 190, 32);

        btnModificar.setText("Modificar");
        btnModificar.setEnabled(false);
        btnModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarActionPerformed(evt);
            }
        });
        getContentPane().add(btnModificar);
        btnModificar.setBounds(215, 480, 190, 32);

        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(179, 38, 30));
        btnEliminar.setText("Eliminar");
        btnEliminar.setEnabled(false);
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        getContentPane().add(btnEliminar);
        btnEliminar.setBounds(20, 520, 190, 32);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        getContentPane().add(btnLimpiar);
        btnLimpiar.setBounds(215, 520, 190, 32);

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(31, 56, 100));
        jLabel12.setText("Estudiantes registrados");
        getContentPane().add(jLabel12);
        jLabel12.setBounds(430, 10, 207, 24);

        jLabel13.setText("Buscar");
        getContentPane().add(jLabel13);
        jLabel13.setBounds(850, 12, 50, 22);

        txtFiltro.setToolTipText("Código, documento, nombre o apellido");
        txtFiltro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFiltroKeyReleased(evt);
            }
        });
        getContentPane().add(txtFiltro);
        txtFiltro.setBounds(900, 8, 305, 26);

        tblEstudiantes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Documento", "Estudiante", "Edad", "Carrera", "Ciclos", "Tipo", "Última visita"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrEstudiantes.setViewportView(tblEstudiantes);

        getContentPane().add(scrEstudiantes);
        scrEstudiantes.setBounds(430, 42, 775, 230);

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(31, 56, 100));
        jLabel14.setText("Datos del apoderado");
        getContentPane().add(jLabel14);
        jLabel14.setBounds(430, 282, 173, 24);

        jLabel15.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(90, 100, 120));
        jLabel15.setText("Obligatorio si es menor de 18 años. Si ya está registrado (hermanos), escriba su documento y pulse Buscar.");
        getContentPane().add(jLabel15);
        jLabel15.setBounds(615, 286, 590, 20);

        jLabel16.setText("Tipo de documento");
        getContentPane().add(jLabel16);
        jLabel16.setBounds(430, 314, 120, 22);

        cboApoTipoDoc.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "DNI", "CE" }));
        getContentPane().add(cboApoTipoDoc);
        cboApoTipoDoc.setBounds(555, 312, 90, 26);

        jLabel17.setText("N° de documento");
        getContentPane().add(jLabel17);
        jLabel17.setBounds(805, 314, 115, 22);

        txtApoDocumento.setToolTipText("8 dígitos (DNI) o 9 (CE)");
        getContentPane().add(txtApoDocumento);
        txtApoDocumento.setBounds(925, 312, 185, 26);

        btnBuscarApoderado.setText("Buscar");
        btnBuscarApoderado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarApoderadoActionPerformed(evt);
            }
        });
        getContentPane().add(btnBuscarApoderado);
        btnBuscarApoderado.setBounds(1115, 311, 90, 28);

        jLabel18.setText("Nombres");
        getContentPane().add(jLabel18);
        jLabel18.setBounds(430, 348, 120, 22);

        getContentPane().add(txtApoNombres);
        txtApoNombres.setBounds(555, 346, 230, 26);

        jLabel19.setText("Parentesco");
        getContentPane().add(jLabel19);
        jLabel19.setBounds(805, 348, 115, 22);

        cboParentesco.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "(elija)", "PADRE", "MADRE", "HERMANO(A)", "ABUELO(A)", "TIO(A)", "TUTOR LEGAL", "OTRO" }));
        getContentPane().add(cboParentesco);
        cboParentesco.setBounds(925, 346, 180, 26);

        jLabel20.setText("Apellido paterno");
        getContentPane().add(jLabel20);
        jLabel20.setBounds(430, 382, 120, 22);

        getContentPane().add(txtApoPaterno);
        txtApoPaterno.setBounds(555, 380, 230, 26);

        jLabel21.setText("Teléfono");
        getContentPane().add(jLabel21);
        jLabel21.setBounds(805, 382, 115, 22);

        txtApoTelefono.setToolTipText("9 dígitos, empieza con 9");
        getContentPane().add(txtApoTelefono);
        txtApoTelefono.setBounds(925, 380, 280, 26);

        jLabel22.setText("Apellido materno");
        getContentPane().add(jLabel22);
        jLabel22.setBounds(430, 416, 120, 22);

        getContentPane().add(txtApoMaterno);
        txtApoMaterno.setBounds(555, 414, 230, 26);

        jLabel23.setText("Correo (opcional)");
        getContentPane().add(jLabel23);
        jLabel23.setBounds(805, 416, 115, 22);

        txtApoCorreo.setToolTipText("nombre@gmail.com");
        getContentPane().add(txtApoCorreo);
        txtApoCorreo.setBounds(925, 414, 280, 26);

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(31, 56, 100));
        jLabel24.setText("Historial del estudiante seleccionado");
        getContentPane().add(jLabel24);
        jLabel24.setBounds(430, 452, 328, 24);

        txaHistorial.setEditable(false);
        txaHistorial.setColumns(20);
        txaHistorial.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        txaHistorial.setRows(5);
        scrHistorial.setViewportView(txaHistorial);

        getContentPane().add(scrHistorial);
        scrHistorial.setBounds(430, 478, 775, 80);

        jLabel25.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(90, 100, 120));
        jLabel25.setText("Seleccione una fila para modificar, eliminar o ver el historial. Solo se elimina a un estudiante sin matrículas ni asistencias.");
        getContentPane().add(jLabel25);
        jLabel25.setBounds(430, 565, 775, 20);

        setBounds(0, 0, 1238, 650);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscar();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        registrar();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        modificar();
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void txtFiltroKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFiltroKeyReleased
        filtrar();
    }//GEN-LAST:event_txtFiltroKeyReleased

    private void btnBuscarApoderadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarApoderadoActionPerformed
        buscarApoderado();
    }//GEN-LAST:event_btnBuscarApoderadoActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnBuscarApoderado;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboApoTipoDoc;
    private javax.swing.JComboBox<String> cboParentesco;
    private javax.swing.JComboBox<String> cboTipoDoc;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblModo;
    private javax.swing.JScrollPane scrEstudiantes;
    private javax.swing.JScrollPane scrHistorial;
    private javax.swing.JTable tblEstudiantes;
    private javax.swing.JTextArea txaHistorial;
    private javax.swing.JTextField txtApoCorreo;
    private javax.swing.JTextField txtApoDocumento;
    private javax.swing.JTextField txtApoMaterno;
    private javax.swing.JTextField txtApoNombres;
    private javax.swing.JTextField txtApoPaterno;
    private javax.swing.JTextField txtApoTelefono;
    private javax.swing.JTextField txtCarrera;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtColegio;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtFiltro;
    private javax.swing.JTextField txtMaterno;
    private javax.swing.JTextField txtNacimiento;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtPaterno;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
