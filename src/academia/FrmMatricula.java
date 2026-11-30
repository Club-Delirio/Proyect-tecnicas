package academia;

import javax.swing.table.DefaultTableModel;

/**
 * Ventana de matricula: campana vigente, cotizacion con el desglose del
 * precio y registro de la matricula con su cronograma de cuotas.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class FrmMatricula extends javax.swing.JInternalFrame implements Refrescable {
    private VentanaPrincipal principal;

    public FrmMatricula(VentanaPrincipal principal) {
        this.principal = principal;
        initComponents();
        FormularioBase.prepararTabla(tblCronograma, 100, 200, 200, 200);
        txaDesglose.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 13));
    }

    @Override
    public void refrescar() {
        String estudiante = FormularioBase.codigoDe(cboEstudiante.getSelectedItem());
        String tutor = FormularioBase.codigoDe(cboTutor.getSelectedItem());
        String ciclo = FormularioBase.codigoDe(cboCiclo.getSelectedItem());
        cboEstudiante.removeAllItems();
        cboTutor.removeAllItems();
        cboCiclo.removeAllItems();
        for (Estudiante e : principal.getPersonas().listarEstudiantes()) {
            cboEstudiante.addItem(e.getCodigo() + " - " + e.getNombreEnNomina());
        }
        for (Docente d : principal.getPersonas().listarDocentes()) {
            cboTutor.addItem(d.getCodigo() + " - " + d.getNombreEnNomina() + " (" + d.getEspecialidad() + ")");
        }
        for (Ciclo c : principal.getCiclos().listarCiclos()) {
            cboCiclo.addItem(c.getCodigo() + " - " + c.getNombre() + "  [" + c.getMatriculados() + "/"
                    + c.getVacantes() + " " + c.getEstado() + "]");
        }
        FormularioBase.reseleccionar(cboEstudiante, estudiante);
        FormularioBase.reseleccionar(cboTutor, tutor);
        FormularioBase.reseleccionar(cboCiclo, ciclo);
        lblCampana.setText("Vigente: " + principal.getMatriculas().obtenerCampanaVigente());
    }

    // Evento del combo Forma de pago: las cuotas solo se eligen si es FRACCIONADO
    private void cambiarFormaPago() {
        cboCuotas.setEnabled("FRACCIONADO".equals(FormularioBase.texto(cboPago)));
    }

    private void aplicarCampana() {
        FormularioBase.iniciarValidacion();
        Campana campana = new Campana();
        campana.setNombre(txtCampana.getText());
        campana.setDescuento(FormularioBase.leerDecimal(txtDescuento, "%"));
        String errores = FormularioBase.terminarValidacion();
        if (errores.length() > 0) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean guardada = principal.getMatriculas().registrarCampana(campana);
        errores = FormularioBase.terminarValidacion();
        if (!guardada) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        txtCampana.setText("");
        txtDescuento.setText("");
        principal.refrescarTodo();
        FormularioBase.mostrarMensaje(this, "Campaña vigente: " + campana
                + ".\nSe aplica a las cotizaciones y matrículas desde ahora.");
    }

    private void cotizar() {
        Matricula m = this.armarMatricula();
        if (m != null) {
            this.mostrarDesglose(m);
            lblResultado.setText("COTIZACIÓN: no se registró ninguna matrícula");
        }
    }

    // Crea la matricula con lo elegido y calcula su precio; todavia no la registra
    private Matricula armarMatricula() {
        Estudiante est = principal.getPersonas().buscarEstudiante(FormularioBase.codigoDe(cboEstudiante.getSelectedItem()));
        Docente tutor = principal.getPersonas().buscarDocente(FormularioBase.codigoDe(cboTutor.getSelectedItem()));
        Ciclo ciclo = principal.getCiclos().buscarCiclo(FormularioBase.codigoDe(cboCiclo.getSelectedItem()));
        if (est == null || tutor == null || ciclo == null) {
            FormularioBase.mostrarError(this, "Error: elija un estudiante, un tutor y un ciclo");
            return null;
        }
        Matricula m = new Matricula(est, tutor, ciclo, principal.getMatriculas().obtenerCampanaVigente());
        m.setForma_pago(FormularioBase.texto(cboPago));
        if (m.getForma_pago().equals("FRACCIONADO")) {
            m.setNro_cuotas(Integer.parseInt(FormularioBase.texto(cboCuotas)));
        }
        m.calcularPrecioFinal(); // aqui la matricula crea sus cuotas (composicion)
        return m;
    }

    private void matricular() {
        Matricula m = this.armarMatricula();
        if (m == null) {
            return;
        }
        Ciclo c = m.getCiclo();
        if (!c.hayVacantes()) {
            FormularioBase.mostrarError(this, "Error: sin vacantes, el ciclo " + c.getCodigo() + " ya está "
                    + c.getEstado() + " (" + c.getMatriculados() + "/" + c.getVacantes() + ")");
            return;
        }
        if (principal.getMatriculas().existeMatricula(m.getEstudiante().getCodigo(), c.getCodigo())) {
            FormularioBase.mostrarError(this, "Error: " + m.getEstudiante().getNombreCompleto()
                    + " ya está matriculado en " + c.getCodigo());
            return;
        }
        this.mostrarDesglose(m);
        if (!FormularioBase.confirmar(this, "¿Confirmar la matrícula de " + m.getEstudiante().getNombreCompleto()
                + " en " + c.getCodigo() + " por " + FormularioBase.soles(m.getPrecio_final()) + "?")) {
            lblResultado.setText("Matrícula cancelada; la vacante sigue disponible");
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean registrada = principal.getMatriculas().agregarMatricula(m);
        String errores = FormularioBase.terminarValidacion();
        if (!registrada) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        lblResultado.setText("Matrícula " + m.getCodigo() + " registrada");
        principal.refrescarTodo();
        Ciclo actualizado = principal.getCiclos().buscarCiclo(c.getCodigo());
        Estudiante est = principal.getPersonas().buscarEstudiante(m.getEstudiante().getCodigo());
        FormularioBase.mostrarMensaje(this, "Matrícula " + m.getCodigo() + " registrada con " + m.getCuotas().size()
                + " cuota(s).\n" + c.getCodigo() + " tiene ahora " + actualizado.vacantesDisponibles() + " vacante(s).\n"
                + "Estudiante: " + est.calcularTipoEstudiante() + " (" + est.getMatriculas().size() + " ciclo(s))");
    }

    // Muestra el desglose del precio y el cronograma de cuotas
    private void mostrarDesglose(Matricula m) {
        Ciclo c = m.getCiclo();
        String texto = c.getTipo() + ": " + c.getNombre() + " (" + c.calcularCategoria() + ", " + c.getModalidad() + ")\n"
                + "Estudiante : " + m.getEstudiante().getNombreCompleto() + "\n"
                + "Tutor      : " + m.getTutor().getNombreCompleto() + "\n\n"
                + String.format("Costo base             : %12s%n", FormularioBase.soles(c.getCosto_base()))
                + String.format("(-) Desc. campaña      : %12s  [%s %.1f%%]%n", FormularioBase.soles(m.getMonto_campana()),
                        m.getNombre_campana(), m.getDesc_campana())
                + String.format("(-) Desc. del ciclo    : %12s  [%.1f%%]%n", FormularioBase.soles(m.getMonto_descuento()),
                        c.calcularDescuento())
                + String.format("Subtotal               : %12s%n", FormularioBase.soles(m.getSubtotal()))
                + String.format("(+) Recargo fraccion.  : %12s  [%.1f%%]%n", FormularioBase.soles(m.getRecargo()),
                        m.calcularPorcentajeRecargo())
                + String.format("PRECIO FINAL           : %12s%n", FormularioBase.soles(m.getPrecio_final()));
        if (m.getForma_pago().equals("FRACCIONADO")) {
            texto = texto + "En " + m.getNro_cuotas() + " cuotas de " + FormularioBase.soles(m.getCuota_mensual()) + "\n";
        }
        txaDesglose.setText(texto);
        DefaultTableModel modelo = (DefaultTableModel) tblCronograma.getModel();
        modelo.setRowCount(0);
        for (Cuota q : m.getCuotas()) {
            modelo.addRow(new Object[]{q.getNumero(), FormularioBase.soles(q.getMonto()), q.getFec_vencimiento(), q.getEstado()});
        }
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
        txtCampana = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtDescuento = new javax.swing.JTextField();
        btnAplicar = new javax.swing.JButton();
        lblCampana = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        cboEstudiante = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        cboTutor = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        cboCiclo = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        cboPago = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        cboCuotas = new javax.swing.JComboBox<>();
        btnCotizar = new javax.swing.JButton();
        btnMatricular = new javax.swing.JButton();
        lblResultado = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        scrDesglose = new javax.swing.JScrollPane();
        txaDesglose = new javax.swing.JTextArea();
        jLabel11 = new javax.swing.JLabel();
        scrCronograma = new javax.swing.JScrollPane();
        tblCronograma = new javax.swing.JTable();

        setClosable(true);
        setIconifiable(true);
        setTitle("Matrícula y cotización");
        getContentPane().setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(31, 56, 100));
        jLabel1.setText("Campaña de descuento vigente");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(20, 10, 250, 24);

        jLabel2.setText("Nombre");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(20, 44, 55, 22);

        txtCampana.setToolTipText("Ejemplo: CAMPAÑA ESCOLAR");
        getContentPane().add(txtCampana);
        txtCampana.setBounds(80, 40, 180, 26);

        jLabel3.setText("% (0 a 25)");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(272, 44, 75, 22);

        getContentPane().add(txtDescuento);
        txtDescuento.setBounds(352, 40, 60, 26);

        btnAplicar.setText("Aplicar");
        btnAplicar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAplicarActionPerformed(evt);
            }
        });
        getContentPane().add(btnAplicar);
        btnAplicar.setBounds(422, 38, 90, 30);

        lblCampana.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblCampana.setForeground(new java.awt.Color(27, 120, 60));
        lblCampana.setText("-");
        getContentPane().add(lblCampana);
        lblCampana.setBounds(527, 44, 680, 22);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(31, 56, 100));
        jLabel4.setText("Datos de la matrícula");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(20, 84, 190, 24);

        jLabel5.setText("Estudiante");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(20, 118, 100, 22);

        cboEstudiante.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        getContentPane().add(cboEstudiante);
        cboEstudiante.setBounds(125, 116, 335, 26);

        jLabel6.setText("Tutor");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(20, 156, 100, 22);

        cboTutor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        getContentPane().add(cboTutor);
        cboTutor.setBounds(125, 154, 335, 26);

        jLabel7.setText("Ciclo");
        getContentPane().add(jLabel7);
        jLabel7.setBounds(20, 194, 100, 22);

        cboCiclo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {  }));
        getContentPane().add(cboCiclo);
        cboCiclo.setBounds(125, 192, 335, 26);

        jLabel8.setText("Forma de pago");
        getContentPane().add(jLabel8);
        jLabel8.setBounds(20, 232, 100, 22);

        cboPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "CONTADO", "FRACCIONADO" }));
        cboPago.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboPagoActionPerformed(evt);
            }
        });
        getContentPane().add(cboPago);
        cboPago.setBounds(125, 230, 170, 26);

        jLabel9.setText("Cuotas");
        getContentPane().add(jLabel9);
        jLabel9.setBounds(310, 232, 55, 22);

        cboCuotas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2", "3", "4" }));
        cboCuotas.setEnabled(false);
        getContentPane().add(cboCuotas);
        cboCuotas.setBounds(370, 230, 90, 26);

        btnCotizar.setText("Cotizar (no registra)");
        btnCotizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCotizarActionPerformed(evt);
            }
        });
        getContentPane().add(btnCotizar);
        btnCotizar.setBounds(20, 278, 215, 32);

        btnMatricular.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnMatricular.setForeground(new java.awt.Color(31, 56, 100));
        btnMatricular.setText("Matricular");
        btnMatricular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMatricularActionPerformed(evt);
            }
        });
        getContentPane().add(btnMatricular);
        btnMatricular.setBounds(245, 278, 215, 32);

        lblResultado.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblResultado.setForeground(new java.awt.Color(31, 56, 100));
        lblResultado.setText(" ");
        getContentPane().add(lblResultado);
        lblResultado.setBounds(20, 322, 440, 24);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(31, 56, 100));
        jLabel10.setText("Desglose del precio");
        getContentPane().add(jLabel10);
        jLabel10.setBounds(490, 84, 173, 24);

        txaDesglose.setEditable(false);
        txaDesglose.setColumns(20);
        txaDesglose.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        txaDesglose.setRows(5);
        scrDesglose.setViewportView(txaDesglose);

        getContentPane().add(scrDesglose);
        scrDesglose.setBounds(490, 114, 715, 232);

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(31, 56, 100));
        jLabel11.setText("Cronograma de pagos (cuotas que crea la matrícula: composición)");
        getContentPane().add(jLabel11);
        jLabel11.setBounds(20, 356, 600, 24);

        tblCronograma.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cuota", "Monto", "Vence", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrCronograma.setViewportView(tblCronograma);

        getContentPane().add(scrCronograma);
        scrCronograma.setBounds(20, 386, 1185, 200);

        setBounds(0, 0, 1238, 650);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAplicarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAplicarActionPerformed
        aplicarCampana();
    }//GEN-LAST:event_btnAplicarActionPerformed

    private void cboPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboPagoActionPerformed
        cambiarFormaPago();
    }//GEN-LAST:event_cboPagoActionPerformed

    private void btnCotizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCotizarActionPerformed
        cotizar();
    }//GEN-LAST:event_btnCotizarActionPerformed

    private void btnMatricularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMatricularActionPerformed
        matricular();
    }//GEN-LAST:event_btnMatricularActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAplicar;
    private javax.swing.JButton btnCotizar;
    private javax.swing.JButton btnMatricular;
    private javax.swing.JComboBox<String> cboCiclo;
    private javax.swing.JComboBox<String> cboCuotas;
    private javax.swing.JComboBox<String> cboEstudiante;
    private javax.swing.JComboBox<String> cboPago;
    private javax.swing.JComboBox<String> cboTutor;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblCampana;
    private javax.swing.JLabel lblResultado;
    private javax.swing.JScrollPane scrCronograma;
    private javax.swing.JScrollPane scrDesglose;
    private javax.swing.JTable tblCronograma;
    private javax.swing.JTextArea txaDesglose;
    private javax.swing.JTextField txtCampana;
    private javax.swing.JTextField txtDescuento;
    // End of variables declaration//GEN-END:variables
}
