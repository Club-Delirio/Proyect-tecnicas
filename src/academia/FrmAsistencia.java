package academia;

import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana de control de asistencia: registro por sesion, eliminacion de un
 * registro equivocado y reporte del porcentaje con la alerta de riesgo.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class FrmAsistencia extends javax.swing.JInternalFrame implements Refrescable {
    private VentanaPrincipal principal;
    private ArrayList<Asistencia> registros = new ArrayList<>(); // el registro de cada fila de la tabla
    private boolean cargando = false;

    public FrmAsistencia(VentanaPrincipal principal) {
        this.principal = principal;
        initComponents();
        FormularioBase.prepararTabla(tblRegistros, 75, 85, 140, 95);
        FormularioBase.prepararTabla(tblReporte, 70, 220, 75, 65, 70, 60, 160);
        txtFecha.setText(FormularioBase.fecha(LocalDate.now()));
    }

    @Override
    public void refrescar() {
        String ciclo = FormularioBase.codigoDe(cboCiclo.getSelectedItem());
        this.cargando = true;
        cboCiclo.removeAllItems();
        for (Ciclo c : principal.getCiclos().listarCiclos()) {
            cboCiclo.addItem(c.getCodigo() + " - " + c.getNombre());
        }
        FormularioBase.reseleccionar(cboCiclo, ciclo);
        this.cargando = false;
        this.cambiarCiclo();
        // Cada fila del reporte es {codigo, estudiante, ciclo, asistio, sesiones}
        DefaultTableModel modelo = (DefaultTableModel) tblReporte.getModel();
        modelo.setRowCount(0);
        for (Object[] f : principal.getAsistencias().reportePorMatricula()) {
            int porcentaje = (int) Math.round((Integer) f[3] * 100.0 / (Integer) f[4]);
            modelo.addRow(new Object[]{f[0], f[1], f[2], f[3], f[4], porcentaje + "%",
                porcentaje < 70 ? "RIESGO DE DESERCIÓN" : ""});
        }
        AsistenciaController a = principal.getAsistencias();
        lblTotales.setText("Presentes: " + a.contarPorEstado("PRESENTE") + "    Tardanzas: " + a.contarPorEstado("TARDANZA")
                + "    Ausentes: " + a.contarPorEstado("AUSENTE") + "    Justificados: " + a.contarPorEstado("JUSTIFICADO")
                + "    |    En riesgo: " + a.contarEnRiesgo() + " estudiante(s)");
    }

    // Evento del combo Ciclo: solo los estudiantes matriculados en ese ciclo y sus registros
    private void cambiarCiclo() {
        if (this.cargando) {
            return;
        }
        String estudiante = FormularioBase.codigoDe(cboEstudiante.getSelectedItem());
        cboEstudiante.removeAllItems();
        DefaultTableModel modelo = (DefaultTableModel) tblRegistros.getModel();
        modelo.setRowCount(0);
        registros.clear();
        Ciclo c = principal.getCiclos().buscarCiclo(FormularioBase.codigoDe(cboCiclo.getSelectedItem()));
        if (c == null) {
            return;
        }
        for (Matricula m : principal.getMatriculas().listarMatriculas(c)) {
            cboEstudiante.addItem(m.getEstudiante().getCodigo() + " - " + m.getEstudiante().getNombreEnNomina());
        }
        FormularioBase.reseleccionar(cboEstudiante, estudiante);
        for (Asistencia a : principal.getAsistencias().listarAsistencias(c.getCodigo())) {
            registros.add(a);
            modelo.addRow(new Object[]{a.getCodigo(), a.getFecha(), a.getEstudiante().getNombreEnNomina(), a.getEstado()});
        }
    }

    private void registrar() {
        Ciclo c = principal.getCiclos().buscarCiclo(FormularioBase.codigoDe(cboCiclo.getSelectedItem()));
        Estudiante est = principal.getPersonas().buscarEstudiante(FormularioBase.codigoDe(cboEstudiante.getSelectedItem()));
        if (c == null || est == null) {
            FormularioBase.mostrarError(this, "Error: elija un ciclo y un estudiante matriculado en él");
            return;
        }
        FormularioBase.iniciarValidacion();
        LocalDate fecha = FormularioBase.leerFecha(txtFecha, "la sesión");
        Asistencia a = new Asistencia(est, c, fecha);
        a.setEstado(FormularioBase.texto(cboEstado));
        a.setObservacion(txtObservacion.getText());
        String errores = FormularioBase.terminarValidacion();
        if (errores.length() > 0) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean registrada = principal.getAsistencias().agregarAsistencia(a);
        errores = FormularioBase.terminarValidacion();
        if (!registrada) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        txtObservacion.setText("");
        principal.refrescarTodo();
        int porcentaje = principal.getAsistencias().calcularPorcentaje(est.getCodigo(), c.getCodigo());
        FormularioBase.mostrarMensaje(this, "Asistencia " + a.getCodigo() + " registrada: " + est.getNombreEnNomina()
                + " — " + a.getEstado() + "\nAsistencia en " + c.getCodigo() + ": " + porcentaje + "%"
                + (porcentaje < 70 ? "  (RIESGO DE DESERCIÓN)" : "")
                + (porcentaje < 70 && est.tieneApoderado() ? "\nAvise al apoderado — " + est.getApoderado().getContacto() : ""));
    }

    private void eliminar() {
        int fila = tblRegistros.getSelectedRow();
        if (fila < 0) {
            FormularioBase.mostrarError(this, "Error: seleccione un registro en la tabla de registros del ciclo");
            return;
        }
        Asistencia a = registros.get(fila);
        if (!FormularioBase.confirmar(this, "¿Eliminar la asistencia " + a.getCodigo() + " de "
                + a.getEstudiante().getNombreEnNomina() + " del " + a.getFecha() + "?")) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean eliminada = principal.getAsistencias().eliminarAsistencia(a.getCodigo());
        String errores = FormularioBase.terminarValidacion();
        if (!eliminada) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        principal.refrescarTodo();
        FormularioBase.mostrarMensaje(this, "Asistencia " + a.getCodigo() + " eliminada.");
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
        jLabel2 = new javax.swing.JLabel();
        cboCiclo = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cboEstudiante = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cboEstado = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        txtObservacion = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        scrRegistros = new javax.swing.JScrollPane();
        tblRegistros = new javax.swing.JTable();
        btnEliminar = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        scrReporte = new javax.swing.JScrollPane();
        tblReporte = new javax.swing.JTable();
        lblTotales = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setTitle("Control de asistencia");
        getContentPane().setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(31, 56, 100));
        jLabel1.setText("Registrar asistencia");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(20, 10, 182, 24);

        jLabel2.setText("Ciclo");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(20, 44, 120, 22);

        cboCiclo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        cboCiclo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboCicloActionPerformed(evt);
            }
        });
        getContentPane().add(cboCiclo);
        cboCiclo.setBounds(145, 42, 270, 26);

        jLabel3.setText("Estudiante");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(20, 80, 120, 22);

        cboEstudiante.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        getContentPane().add(cboEstudiante);
        cboEstudiante.setBounds(145, 78, 270, 26);

        jLabel4.setText("Fecha (dd/mm/aaaa)");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(20, 116, 120, 22);

        getContentPane().add(txtFecha);
        txtFecha.setBounds(145, 114, 270, 26);

        jLabel5.setText("Estado");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(20, 152, 120, 22);

        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "PRESENTE", "TARDANZA", "AUSENTE", "JUSTIFICADO" }));
        getContentPane().add(cboEstado);
        cboEstado.setBounds(145, 150, 270, 26);

        jLabel6.setText("Observación");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(20, 188, 120, 22);

        txtObservacion.setToolTipText("Opcional");
        getContentPane().add(txtObservacion);
        txtObservacion.setBounds(145, 186, 270, 26);

        btnRegistrar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRegistrar.setForeground(new java.awt.Color(31, 56, 100));
        btnRegistrar.setText("Registrar asistencia");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        getContentPane().add(btnRegistrar);
        btnRegistrar.setBounds(145, 226, 270, 32);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(31, 56, 100));
        jLabel7.setText("Registros del ciclo elegido");
        getContentPane().add(jLabel7);
        jLabel7.setBounds(20, 276, 242, 24);

        tblRegistros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Fecha", "Estudiante", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrRegistros.setViewportView(tblRegistros);

        getContentPane().add(scrRegistros);
        scrRegistros.setBounds(20, 306, 395, 240);

        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(179, 38, 30));
        btnEliminar.setText("Eliminar registro seleccionado");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        getContentPane().add(btnEliminar);
        btnEliminar.setBounds(20, 556, 395, 32);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(31, 56, 100));
        jLabel8.setText("Reporte de asistencia por matrícula");
        getContentPane().add(jLabel8);
        jLabel8.setBounds(435, 10, 311, 24);

        tblReporte.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Estudiante", "Ciclo", "Asistió", "Sesiones", "%", "Alerta"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrReporte.setViewportView(tblReporte);

        getContentPane().add(scrReporte);
        scrReporte.setBounds(435, 42, 770, 480);

        lblTotales.setText("-");
        getContentPane().add(lblTotales);
        lblTotales.setBounds(435, 530, 770, 22);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(90, 100, 120));
        jLabel9.setText("Tardanza y falta justificada cuentan como asistencia. Menos de 70% = riesgo de deserción.");
        getContentPane().add(jLabel9);
        jLabel9.setBounds(435, 556, 700, 20);

        setBounds(0, 0, 1238, 650);
    }// </editor-fold>//GEN-END:initComponents

    private void cboCicloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboCicloActionPerformed
        cambiarCiclo();
    }//GEN-LAST:event_cboCicloActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        registrar();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboCiclo;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JComboBox<String> cboEstudiante;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblTotales;
    private javax.swing.JScrollPane scrRegistros;
    private javax.swing.JScrollPane scrReporte;
    private javax.swing.JTable tblRegistros;
    private javax.swing.JTable tblReporte;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtObservacion;
    // End of variables declaration//GEN-END:variables
}
