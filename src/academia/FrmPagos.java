package academia;

import javax.swing.table.DefaultTableModel;

/**
 * Ventana de pagos y anulaciones: cronograma de cuotas de cada matricula,
 * pago de cuotas y anulacion de matriculas sin pagos.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class FrmPagos extends javax.swing.JInternalFrame implements Refrescable {
    private VentanaPrincipal principal;
    private boolean cargando = false; // evita que el evento del combo se dispare mientras se recarga

    public FrmPagos(VentanaPrincipal principal) {
        this.principal = principal;
        initComponents();
        FormularioBase.prepararTabla(tblCuotas, 80, 140, 150, 130, 150);
    }

    @Override
    public void refrescar() {
        String elegida = FormularioBase.codigoDe(cboMatricula.getSelectedItem());
        this.cargando = true;
        cboMatricula.removeAllItems();
        for (Matricula m : principal.getMatriculas().listarMatriculas()) {
            cboMatricula.addItem(m.getCodigo() + " - " + m.getEstudiante().getNombreEnNomina() + " - "
                    + m.getCiclo().getNombre() + " - " + m.getForma_pago());
        }
        FormularioBase.reseleccionar(cboMatricula, elegida);
        this.cargando = false;
        this.mostrarCuotas();
    }

    private Matricula elegida() {
        return principal.getMatriculas().buscarMatricula(FormularioBase.codigoDe(cboMatricula.getSelectedItem()));
    }

    // Evento del combo: muestra el cronograma de la matricula elegida
    private void mostrarCuotas() {
        if (this.cargando) {
            return;
        }
        DefaultTableModel modelo = (DefaultTableModel) tblCuotas.getModel();
        modelo.setRowCount(0);
        Matricula m = this.elegida();
        if (m == null) {
            lblResumen.setText("No hay matrículas registradas");
            lblSaldo.setText("");
            lblCiclo.setText("");
            return;
        }
        for (Cuota q : m.getCuotas()) {
            modelo.addRow(new Object[]{q.getNumero(), FormularioBase.soles(q.getMonto()), q.getFec_vencimiento(),
                q.getEstado(), q.isPagada() ? String.valueOf(q.getFec_pago()) : "—"});
        }
        lblResumen.setText(m.getEstudiante().getNombreCompleto() + "  |  " + m.getCiclo().getCodigo() + " "
                + m.getCiclo().getNombre() + "  |  Precio final " + FormularioBase.soles(m.getPrecio_final())
                + "  |  Cuotas pagadas " + m.contarCuotasPagadas() + " de " + m.getCuotas().size());
        lblSaldo.setText("Pagado: " + FormularioBase.soles(m.calcularMontoPagado()) + "      Saldo pendiente: "
                + FormularioBase.soles(m.calcularSaldoPendiente()));
        lblCiclo.setText("<html>Tutor: " + m.getTutor().getNombreCompleto() + "<br>Campaña: " + m.getNombre_campana()
                + " (" + m.getDesc_campana() + "%) · Matriculado el " + m.getFecha() + "</html>");
    }

    private void pagar() {
        Matricula m = this.elegida();
        int fila = tblCuotas.getSelectedRow();
        if (m == null || fila < 0) {
            FormularioBase.mostrarError(this, "Error: seleccione una cuota en la tabla");
            return;
        }
        Cuota cuota = m.getCuotas().get(fila);
        FormularioBase.iniciarValidacion();
        boolean pagada = principal.getMatriculas().registrarPagoCuota(m.getCodigo(), cuota.getNumero());
        String errores = FormularioBase.terminarValidacion();
        if (!pagada) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        principal.refrescarTodo();
        Matricula actualizada = this.elegida();
        FormularioBase.mostrarMensaje(this, "Cuota " + cuota.getNumero() + " de " + m.getCodigo()
                + " pagada.\nSaldo pendiente: " + FormularioBase.soles(actualizada.calcularSaldoPendiente()));
    }

    private void anular() {
        Matricula m = this.elegida();
        if (m == null) {
            FormularioBase.mostrarError(this, "Error: no hay ninguna matrícula elegida");
            return;
        }
        if (!FormularioBase.confirmar(this, "¿Anular la matrícula " + m.getCodigo() + " de "
                + m.getEstudiante().getNombreCompleto() + "?\nLa vacante vuelve a " + m.getCiclo().getCodigo()
                + " y sus " + m.getCuotas().size() + " cuota(s) se eliminan.")) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean anulada = principal.getMatriculas().eliminarMatricula(m.getCodigo());
        String errores = FormularioBase.terminarValidacion();
        if (!anulada) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        principal.refrescarTodo();
        FormularioBase.mostrarMensaje(this, "Matrícula " + m.getCodigo() + " anulada.\n" + m.getCiclo().getCodigo()
                + " tiene ahora " + principal.getCiclos().buscarCiclo(m.getCiclo().getCodigo()).vacantesDisponibles()
                + " vacante(s) libre(s).");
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
        cboMatricula = new javax.swing.JComboBox<>();
        lblResumen = new javax.swing.JLabel();
        lblSaldo = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        scrCuotas = new javax.swing.JScrollPane();
        tblCuotas = new javax.swing.JTable();
        btnPagar = new javax.swing.JButton();
        btnAnular = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        lblReglas = new javax.swing.JLabel();
        lblCiclo = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setTitle("Pagos y anulaciones");
        getContentPane().setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(31, 56, 100));
        jLabel1.setText("Matrícula");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(20, 10, 87, 24);

        cboMatricula.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        cboMatricula.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboMatriculaActionPerformed(evt);
            }
        });
        getContentPane().add(cboMatricula);
        cboMatricula.setBounds(20, 40, 760, 26);

        lblResumen.setText("-");
        getContentPane().add(lblResumen);
        lblResumen.setBounds(20, 80, 1185, 22);

        lblSaldo.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblSaldo.setForeground(new java.awt.Color(31, 56, 100));
        lblSaldo.setText("-");
        getContentPane().add(lblSaldo);
        lblSaldo.setBounds(20, 106, 1185, 24);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(31, 56, 100));
        jLabel2.setText("Cuotas");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(20, 144, 61, 24);

        tblCuotas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cuota", "Monto", "Vence", "Estado", "Fecha de pago"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrCuotas.setViewportView(tblCuotas);

        getContentPane().add(scrCuotas);
        scrCuotas.setBounds(20, 174, 760, 330);

        btnPagar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPagar.setForeground(new java.awt.Color(31, 56, 100));
        btnPagar.setText("Registrar pago de la cuota seleccionada");
        btnPagar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPagarActionPerformed(evt);
            }
        });
        getContentPane().add(btnPagar);
        btnPagar.setBounds(20, 518, 330, 32);

        btnAnular.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnAnular.setForeground(new java.awt.Color(179, 38, 30));
        btnAnular.setText("Anular matrícula");
        btnAnular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnularActionPerformed(evt);
            }
        });
        getContentPane().add(btnAnular);
        btnAnular.setBounds(530, 518, 250, 32);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(31, 56, 100));
        jLabel3.setText("Reglas");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(810, 144, 61, 24);

        lblReglas.setText("<html>• Se paga la cuota que se selecciona en la tabla, con la fecha de hoy.<br>• Una cuota pagada no se vuelve a pagar.<br>• Una cuota sin pagar cuyo vencimiento ya pasó aparece como VENCIDA.<br>• Solo se puede anular una matrícula que no tenga cuotas pagadas.<br>• Al anularla, sus cuotas se eliminan con ella (composición, ON DELETE CASCADE) y la vacante vuelve al ciclo.</html>");
        lblReglas.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        getContentPane().add(lblReglas);
        lblReglas.setBounds(810, 174, 395, 200);

        lblCiclo.setForeground(new java.awt.Color(90, 100, 120));
        lblCiclo.setText(" ");
        lblCiclo.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        getContentPane().add(lblCiclo);
        lblCiclo.setBounds(810, 395, 395, 60);

        setBounds(0, 0, 1238, 650);
    }// </editor-fold>//GEN-END:initComponents

    private void cboMatriculaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboMatriculaActionPerformed
        mostrarCuotas();
    }//GEN-LAST:event_cboMatriculaActionPerformed

    private void btnPagarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPagarActionPerformed
        pagar();
    }//GEN-LAST:event_btnPagarActionPerformed

    private void btnAnularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnularActionPerformed
        anular();
    }//GEN-LAST:event_btnAnularActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnular;
    private javax.swing.JButton btnPagar;
    private javax.swing.JComboBox<String> cboMatricula;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel lblCiclo;
    private javax.swing.JLabel lblReglas;
    private javax.swing.JLabel lblResumen;
    private javax.swing.JLabel lblSaldo;
    private javax.swing.JScrollPane scrCuotas;
    private javax.swing.JTable tblCuotas;
    // End of variables declaration//GEN-END:variables
}
