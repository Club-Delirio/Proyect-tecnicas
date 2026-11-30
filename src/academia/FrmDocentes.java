package academia;

import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana de docentes: registrar, modificar, eliminar y listar la plana
 * docente con su pago del periodo.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class FrmDocentes extends javax.swing.JInternalFrame implements Refrescable {
    private VentanaPrincipal principal;
    private ArrayList<Docente> filas = new ArrayList<>();
    private Docente seleccionado;

    public FrmDocentes(VentanaPrincipal principal) {
        this.principal = principal;
        initComponents();
        FormularioBase.prepararTabla(tblDocentes, 75, 180, 105, 70, 55, 65, 115, 100);
        tblDocentes.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblDocentes.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                this.cargarEnFicha(filas.get(fila));
            }
        });
    }

    @Override
    public void refrescar() {
        String codigo = this.seleccionado == null ? null : this.seleccionado.getCodigo();
        DefaultTableModel modelo = (DefaultTableModel) tblDocentes.getModel();
        modelo.setRowCount(0);
        filas.clear();
        for (Docente d : principal.getPersonas().listarDocentes(FormularioBase.texto(cboFiltro))) {
            filas.add(d);
            modelo.addRow(new Object[]{d.getCodigo(), d.getNombreEnNomina(), d.getEspecialidad(),
                FormularioBase.soles(d.getTarifa_hora()), d.getHoras_dictadas(), d.getCant_matriculas(),
                FormularioBase.soles(d.getMonto_gestionado()), FormularioBase.soles(d.calcularPagoTotal())});
        }
        lblPlanilla.setText("Planilla docente del periodo: "
                + FormularioBase.soles(principal.getPersonas().calcularPlanillaDocente()));
        if (codigo != null) {
            for (int i = 0; i < filas.size(); i++) {
                if (filas.get(i).getCodigo().equals(codigo)) {
                    tblDocentes.setRowSelectionInterval(i, i);
                }
            }
        }
    }

    private void filtrar() {
        this.refrescar();
    }

    private void registrar() {
        Docente d = this.leerFicha(txtCodigo.getText());
        if (d == null) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean agregado = principal.getPersonas().agregarDocente(d);
        String errores = FormularioBase.terminarValidacion();
        if (!agregado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Docente " + d.getCodigo() + " registrado: " + d.getNombreCompleto()
                + "\nPago por horas: " + FormularioBase.soles(d.calcularPagoHoras()));
        this.limpiar();
        principal.refrescarTodo();
    }

    private void modificar() {
        if (this.seleccionado == null) {
            FormularioBase.mostrarError(this, "Error: seleccione en la tabla al docente que desea modificar");
            return;
        }
        Docente d = this.leerFicha(this.seleccionado.getCodigo());
        if (d == null) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean modificado = principal.getPersonas().modificarDocente(d);
        String errores = FormularioBase.terminarValidacion();
        if (!modificado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Se modificaron los datos de " + d.getCodigo() + " - " + d.getNombreCompleto());
        principal.refrescarTodo();
    }

    private void eliminar() {
        if (this.seleccionado == null) {
            FormularioBase.mostrarError(this, "Error: seleccione en la tabla al docente que desea eliminar");
            return;
        }
        Docente d = this.seleccionado;
        if (!FormularioBase.confirmar(this, "¿Eliminar al docente " + d.getCodigo() + " - " + d.getNombreCompleto()
                + "?\nSe borrará de la base de datos y no se puede deshacer.")) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean eliminado = principal.getPersonas().eliminarDocente(d.getCodigo());
        String errores = FormularioBase.terminarValidacion();
        if (!eliminado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Docente " + d.getCodigo() + " eliminado.");
        this.limpiar();
        principal.refrescarTodo();
    }

    // Crea el Docente con lo escrito en la ficha; si hay errores los muestra y devuelve null
    private Docente leerFicha(String codigo) {
        Docente d = new Docente();
        FormularioBase.iniciarValidacion();
        d.setTipo_doc(FormularioBase.texto(cboTipoDoc));
        d.setNro_doc(txtDocumento.getText().trim());
        d.setCodigo(codigo);
        d.setNombres(txtNombres.getText());
        d.setApe_paterno(txtPaterno.getText());
        d.setApe_materno(txtMaterno.getText());
        d.setTelefono(txtTelefono.getText().trim());
        d.setEspecialidad(FormularioBase.texto(cboEspecialidad));
        d.setTarifa_hora(FormularioBase.leerDecimal(txtTarifa, "Tarifa por hora"));
        d.setBonificacion(FormularioBase.leerDecimal(txtBonificacion, "Bonificación"));
        d.setHoras_dictadas(FormularioBase.leerEntero(txtHoras, "Horas dictadas"));
        String errores = FormularioBase.terminarValidacion();
        if (errores.length() > 0) {
            FormularioBase.mostrarError(this, errores);
            return null;
        }
        return d;
    }

    private void cargarEnFicha(Docente d) {
        this.seleccionado = d;
        cboTipoDoc.setSelectedItem(d.getTipo_doc());
        txtDocumento.setText(d.getNro_doc());
        txtCodigo.setText(d.getCodigo());
        txtCodigo.setEnabled(false);
        txtNombres.setText(d.getNombres());
        txtPaterno.setText(d.getApe_paterno());
        txtMaterno.setText(d.getApe_materno());
        txtTelefono.setText(d.getTelefono());
        cboEspecialidad.setSelectedItem(d.getEspecialidad());
        txtTarifa.setText(String.valueOf(d.getTarifa_hora()));
        txtBonificacion.setText(String.valueOf(d.getBonificacion()));
        txtHoras.setText(String.valueOf(d.getHoras_dictadas()));
        btnModificar.setEnabled(true);
        btnEliminar.setEnabled(true);
        lblModo.setText("Editando a " + d.getCodigo() + " — " + d.getNombreCompleto());
    }

    private void limpiar() {
        this.seleccionado = null;
        tblDocentes.clearSelection();
        cboTipoDoc.setSelectedIndex(0);
        cboEspecialidad.setSelectedIndex(0);
        txtDocumento.setText("");
        txtCodigo.setText("");
        txtCodigo.setEnabled(true);
        txtNombres.setText("");
        txtPaterno.setText("");
        txtMaterno.setText("");
        txtTelefono.setText("");
        txtTarifa.setText("");
        txtBonificacion.setText("");
        txtHoras.setText("");
        btnModificar.setEnabled(false);
        btnEliminar.setEnabled(false);
        lblModo.setText("Nuevo docente");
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
        cboEspecialidad = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        txtTarifa = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtBonificacion = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        txtHoras = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        cboFiltro = new javax.swing.JComboBox<>();
        scrDocentes = new javax.swing.JScrollPane();
        tblDocentes = new javax.swing.JTable();
        lblPlanilla = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setTitle("Docentes");
        getContentPane().setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(31, 56, 100));
        jLabel1.setText("Ficha del docente");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(20, 10, 156, 24);

        lblModo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblModo.setForeground(new java.awt.Color(27, 120, 60));
        lblModo.setText("Nuevo docente");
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
        txtDocumento.setBounds(170, 104, 235, 26);

        jLabel4.setText("Código");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(20, 142, 145, 22);

        txtCodigo.setToolTipText("DOC-000");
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

        jLabel9.setText("Especialidad");
        getContentPane().add(jLabel9);
        jLabel9.setBounds(20, 322, 145, 22);

        cboEspecialidad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "MATEMATICA", "FISICA", "QUIMICA", "BIOLOGIA", "COMUNICACION", "HISTORIA" }));
        getContentPane().add(cboEspecialidad);
        cboEspecialidad.setBounds(170, 320, 235, 26);

        jLabel10.setText("Tarifa por hora S/");
        getContentPane().add(jLabel10);
        jLabel10.setBounds(20, 358, 145, 22);

        txtTarifa.setToolTipText("15 a 120");
        getContentPane().add(txtTarifa);
        txtTarifa.setBounds(170, 356, 235, 26);

        jLabel11.setText("Bonificación %");
        getContentPane().add(jLabel11);
        jLabel11.setBounds(20, 394, 145, 22);

        txtBonificacion.setToolTipText("1 a 5");
        getContentPane().add(txtBonificacion);
        txtBonificacion.setBounds(170, 392, 235, 26);

        jLabel12.setText("Horas dictadas");
        getContentPane().add(jLabel12);
        jLabel12.setBounds(20, 430, 145, 22);

        txtHoras.setToolTipText("0 a 200");
        getContentPane().add(txtHoras);
        txtHoras.setBounds(170, 428, 235, 26);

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

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(31, 56, 100));
        jLabel13.setText("Plana docente");
        getContentPane().add(jLabel13);
        jLabel13.setBounds(430, 10, 121, 24);

        jLabel14.setText("Especialidad");
        getContentPane().add(jLabel14);
        jLabel14.setBounds(905, 12, 85, 22);

        cboFiltro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODAS", "MATEMATICA", "FISICA", "QUIMICA", "BIOLOGIA", "COMUNICACION", "HISTORIA" }));
        cboFiltro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboFiltroActionPerformed(evt);
            }
        });
        getContentPane().add(cboFiltro);
        cboFiltro.setBounds(990, 8, 215, 26);

        tblDocentes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Docente", "Especialidad", "Tarifa", "Horas", "Tutorías", "Gestionado", "Pago total"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrDocentes.setViewportView(tblDocentes);

        getContentPane().add(scrDocentes);
        scrDocentes.setBounds(430, 42, 775, 415);

        lblPlanilla.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblPlanilla.setForeground(new java.awt.Color(31, 56, 100));
        lblPlanilla.setText("-");
        getContentPane().add(lblPlanilla);
        lblPlanilla.setBounds(430, 468, 775, 24);

        jLabel15.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(90, 100, 120));
        jLabel15.setText("Pago total = tarifa x horas + bonificación sobre el monto de las matrículas que tutorea.");
        getContentPane().add(jLabel15);
        jLabel15.setBounds(430, 498, 700, 20);

        jLabel16.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(90, 100, 120));
        jLabel16.setText("Solo se elimina a un docente que no sea tutor de ninguna matrícula.");
        getContentPane().add(jLabel16);
        jLabel16.setBounds(430, 520, 700, 20);

        setBounds(0, 0, 1238, 650);
    }// </editor-fold>//GEN-END:initComponents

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

    private void cboFiltroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboFiltroActionPerformed
        filtrar();
    }//GEN-LAST:event_cboFiltroActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboEspecialidad;
    private javax.swing.JComboBox<String> cboFiltro;
    private javax.swing.JComboBox<String> cboTipoDoc;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblModo;
    private javax.swing.JLabel lblPlanilla;
    private javax.swing.JScrollPane scrDocentes;
    private javax.swing.JTable tblDocentes;
    private javax.swing.JTextField txtBonificacion;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtHoras;
    private javax.swing.JTextField txtMaterno;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtPaterno;
    private javax.swing.JTextField txtTarifa;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
