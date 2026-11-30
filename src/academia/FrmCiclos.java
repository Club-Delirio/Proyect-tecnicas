package academia;

import java.awt.Image;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.ImageIcon;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana de ciclos: registrar, modificar, eliminar y listar la oferta, con
 * filtros por tipo y por categoria. Al elegir un ciclo se muestra su imagen
 * segun el tipo (practica de imagenes: ImageIcon en un JLabel).
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class FrmCiclos extends javax.swing.JInternalFrame implements Refrescable {
    private static final String[] TURNOS = {"MANANA", "TARDE", "NOCHE"};
    private static final String[] AREAS = {"CIENCIAS", "LETRAS", "INGENIERIA"};
    private VentanaPrincipal principal;
    private ArrayList<Ciclo> filas = new ArrayList<>(); // el ciclo de cada fila de la tabla
    private Ciclo seleccionado; // el que se esta modificando (null = nuevo)

    public FrmCiclos(VentanaPrincipal principal) {
        this.principal = principal;
        initComponents();
        FormularioBase.prepararTabla(tblCiclos, 62, 76, 168, 82, 80, 80, 85, 62, 76);
        // Evento: al elegir una fila se carga en la ficha
        tblCiclos.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblCiclos.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                this.cargarEnFicha(filas.get(fila));
            }
        });
        this.cambiarTipo();
    }

    @Override
    public void refrescar() {
        String codigo = this.seleccionado == null ? null : this.seleccionado.getCodigo();
        DefaultTableModel modelo = (DefaultTableModel) tblCiclos.getModel();
        modelo.setRowCount(0);
        filas.clear();
        // Primero el filtro por categoria (se calcula en Java) y luego por tipo
        String tipo = FormularioBase.texto(cboFiltroTipo);
        for (Ciclo c : principal.getCiclos().listarPorCategoria(FormularioBase.texto(cboFiltroCategoria))) {
            if (tipo.equals("TODOS") || (tipo.equals("REGULAR") && c instanceof CicloRegular)
                    || (tipo.equals("INTENSIVO") && c instanceof CicloIntensivo)) {
                filas.add(c);
                modelo.addRow(new Object[]{c.getCodigo(), c.getTipo().replace("CICLO ", ""), c.getNombre(),
                    c.getModalidad(), c.getFec_inicio(), FormularioBase.soles(c.getCosto_base()), c.calcularCategoria(),
                    c.getMatriculados() + "/" + c.getVacantes(), c.getEstado()});
            }
        }
        if (codigo != null) {
            for (int i = 0; i < filas.size(); i++) {
                if (filas.get(i).getCodigo().equals(codigo)) {
                    tblCiclos.setRowSelectionInterval(i, i);
                }
            }
        }
    }

    private void filtrar() {
        this.refrescar();
    }

    // Evento del combo Tipo: cambia los tres ultimos campos segun el tipo de ciclo
    private void cambiarTipo() {
        cboEspecifico.removeAllItems();
        if (cboTipo.getSelectedIndex() == 0) {
            lblEsp1.setText("Turno");
            lblEsp2.setText("Meses de duración");
            lblEsp3.setText("Simulacros");
            for (String t : TURNOS) {
                cboEspecifico.addItem(t);
            }
            txtEsp2.setToolTipText("2 a 10");
            txtEsp3.setToolTipText("1 a 4 por mes");
        } else {
            lblEsp1.setText("Área");
            lblEsp2.setText("Semanas de duración");
            lblEsp3.setText("Horas diarias");
            for (String a : AREAS) {
                cboEspecifico.addItem(a);
            }
            txtEsp2.setToolTipText("2 a 12");
            txtEsp3.setToolTipText("2 a 8");
        }
    }

    private void registrar() {
        Ciclo c = this.leerFicha(txtCodigo.getText(), 0);
        if (c == null) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean agregado = principal.getCiclos().agregarCiclo(c);
        String errores = FormularioBase.terminarValidacion();
        if (!agregado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, c.getTipo() + " " + c.getCodigo() + " registrado.\nCategoría: "
                + c.calcularCategoria() + "   Descuento propio: " + c.calcularDescuento() + "%");
        this.limpiar();
        principal.refrescarTodo();
    }

    private void modificar() {
        if (this.seleccionado == null) {
            FormularioBase.mostrarError(this, "Error: seleccione en la tabla el ciclo que desea modificar");
            return;
        }
        Ciclo c = this.leerFicha(this.seleccionado.getCodigo(), this.seleccionado.getMatriculados());
        if (c == null) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean modificado = principal.getCiclos().modificarCiclo(c);
        String errores = FormularioBase.terminarValidacion();
        if (!modificado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Se modificó el " + c.getTipo().toLowerCase() + " " + c.getCodigo()
                + ".\nCategoría: " + c.calcularCategoria());
        principal.refrescarTodo();
    }

    private void eliminar() {
        if (this.seleccionado == null) {
            FormularioBase.mostrarError(this, "Error: seleccione en la tabla el ciclo que desea eliminar");
            return;
        }
        Ciclo c = this.seleccionado;
        if (!FormularioBase.confirmar(this, "¿Eliminar el " + c.getTipo().toLowerCase() + " " + c.getCodigo() + " - "
                + c.getNombre() + "?\nSe borrará de la base de datos y no se puede deshacer.")) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean eliminado = principal.getCiclos().eliminarCiclo(c.getCodigo());
        String errores = FormularioBase.terminarValidacion();
        if (!eliminado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Ciclo " + c.getCodigo() + " eliminado.");
        this.limpiar();
        principal.refrescarTodo();
    }

    /**
     * Crea el ciclo del tipo elegido (upcasting a Ciclo) y lo llena con los
     * set; los datos propios se llenan con downcasting.
     */
    private Ciclo leerFicha(String codigo, int matriculados) {
        Ciclo c;
        if (cboTipo.getSelectedIndex() == 0) {
            c = new CicloRegular();
        } else {
            c = new CicloIntensivo();
        }
        FormularioBase.iniciarValidacion();
        c.setMatriculados(matriculados); // al modificar, las vacantes no pueden ser menos que los matriculados
        c.setCodigo(codigo);
        c.setNombre(txtNombre.getText());
        LocalDate inicio = FormularioBase.leerFecha(txtInicio, "inicio");
        if (inicio != null) {
            if (this.seleccionado != null && inicio.equals(this.seleccionado.getFec_inicio())) {
                c.cargarFechas(inicio, null); // si no cambio la fecha de inicio, no se revisa su antiguedad
            } else {
                c.setFec_inicio(inicio);
            }
        }
        LocalDate fin = FormularioBase.leerFecha(txtFin, "fin");
        if (fin != null) {
            c.setFec_fin(fin);
        }
        c.setCosto_base(FormularioBase.leerDecimal(txtCosto, "Costo base"));
        c.setModalidad(FormularioBase.texto(cboModalidad));
        c.setVacantes(FormularioBase.leerEntero(txtVacantes, "Vacantes"));
        if (c instanceof CicloRegular) {
            CicloRegular cr = (CicloRegular) c; // downcasting
            cr.setTurno(FormularioBase.texto(cboEspecifico));
            cr.setMeses_duracion(FormularioBase.leerEntero(txtEsp2, "Meses de duración"));
            cr.setNro_simulacros(FormularioBase.leerEntero(txtEsp3, "Simulacros"));
        } else {
            CicloIntensivo ci = (CicloIntensivo) c; // downcasting
            ci.setArea(FormularioBase.texto(cboEspecifico));
            ci.setSemanas_duracion(FormularioBase.leerEntero(txtEsp2, "Semanas de duración"));
            ci.setHoras_diarias(FormularioBase.leerEntero(txtEsp3, "Horas diarias"));
        }
        String errores = FormularioBase.terminarValidacion();
        if (errores.length() > 0) {
            FormularioBase.mostrarError(this, errores);
            return null;
        }
        return c;
    }

    private void cargarEnFicha(Ciclo c) {
        this.seleccionado = c;
        cboTipo.setSelectedIndex(c instanceof CicloRegular ? 0 : 1);
        this.cambiarTipo();
        cboTipo.setEnabled(false);
        txtCodigo.setText(c.getCodigo());
        txtCodigo.setEnabled(false);
        txtNombre.setText(c.getNombre());
        txtInicio.setText(FormularioBase.fecha(c.getFec_inicio()));
        txtFin.setText(FormularioBase.fecha(c.getFec_fin()));
        txtCosto.setText(String.valueOf(c.getCosto_base()));
        cboModalidad.setSelectedItem(c.getModalidad());
        txtVacantes.setText(String.valueOf(c.getVacantes()));
        String detalle;
        if (c instanceof CicloRegular) {
            CicloRegular cr = (CicloRegular) c;
            cboEspecifico.setSelectedItem(cr.getTurno());
            txtEsp2.setText(String.valueOf(cr.getMeses_duracion()));
            txtEsp3.setText(String.valueOf(cr.getNro_simulacros()));
            detalle = "Turno " + cr.getTurno() + ", " + cr.getMeses_duracion() + " meses, "
                    + cr.getNro_simulacros() + " simulacros.";
        } else {
            CicloIntensivo ci = (CicloIntensivo) c;
            cboEspecifico.setSelectedItem(ci.getArea());
            txtEsp2.setText(String.valueOf(ci.getSemanas_duracion()));
            txtEsp3.setText(String.valueOf(ci.getHoras_diarias()));
            detalle = "Área " + ci.getArea() + ", " + ci.getSemanas_duracion() + " semanas, "
                    + ci.getHoras_diarias() + " horas diarias.";
        }
        // Imagen segun el tipo de ciclo (ImageIcon escalado a 120 x 120)
        String imagen = c instanceof CicloRegular ? "ciclo_regular.png" : "ciclo_intensivo.png";
        ImageIcon icono = new ImageIcon(getClass().getResource("/academia/" + imagen));
        lblImagen.setIcon(new ImageIcon(icono.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
        lblDetalle.setText("<html><b>" + c.getTipo() + " " + c.getCodigo() + " — " + c.getNombre() + "</b><br>"
                + c.getModalidad() + ", del " + FormularioBase.fecha(c.getFec_inicio()) + " al "
                + FormularioBase.fecha(c.getFec_fin()) + (c.estaVigente() ? " (vigente)" : "") + "<br>" + detalle + "<br>"
                + "Categoría " + c.calcularCategoria() + " · Descuento propio " + c.calcularDescuento()
                + "% · Matriculados " + c.getMatriculados() + " de " + c.getVacantes()
                + " · Quedan " + c.vacantesDisponibles() + " vacantes · " + c.getEstado() + "</html>");
        btnModificar.setEnabled(true);
        btnEliminar.setEnabled(true);
        lblModo.setText("Editando " + c.getCodigo() + " — " + c.getNombre());
    }

    private void limpiar() {
        this.seleccionado = null;
        tblCiclos.clearSelection();
        cboTipo.setEnabled(true);
        cboTipo.setSelectedIndex(0);
        this.cambiarTipo();
        txtCodigo.setText("");
        txtCodigo.setEnabled(true);
        txtNombre.setText("");
        txtInicio.setText("");
        txtFin.setText("");
        txtCosto.setText("");
        cboModalidad.setSelectedIndex(0);
        txtVacantes.setText("");
        txtEsp2.setText("");
        txtEsp3.setText("");
        lblImagen.setIcon(null);
        lblDetalle.setText("Seleccione un ciclo de la tabla para ver su detalle, modificarlo o eliminarlo.");
        btnModificar.setEnabled(false);
        btnEliminar.setEnabled(false);
        lblModo.setText("Nuevo ciclo");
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
        cboTipo = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtInicio = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtFin = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtCosto = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        cboModalidad = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        txtVacantes = new javax.swing.JTextField();
        lblEsp1 = new javax.swing.JLabel();
        cboEspecifico = new javax.swing.JComboBox<>();
        lblEsp2 = new javax.swing.JLabel();
        txtEsp2 = new javax.swing.JTextField();
        lblEsp3 = new javax.swing.JLabel();
        txtEsp3 = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        cboFiltroTipo = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        cboFiltroCategoria = new javax.swing.JComboBox<>();
        scrCiclos = new javax.swing.JScrollPane();
        tblCiclos = new javax.swing.JTable();
        lblImagen = new javax.swing.JLabel();
        lblDetalle = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();

        setClosable(true);
        setIconifiable(true);
        setTitle("Ciclos");
        getContentPane().setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(31, 56, 100));
        jLabel1.setText("Datos del ciclo");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(20, 10, 139, 24);

        lblModo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblModo.setForeground(new java.awt.Color(27, 120, 60));
        lblModo.setText("Nuevo ciclo");
        getContentPane().add(lblModo);
        lblModo.setBounds(20, 38, 385, 22);

        jLabel2.setText("Tipo");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(20, 70, 145, 22);

        cboTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "CICLO REGULAR", "CICLO INTENSIVO" }));
        cboTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboTipoActionPerformed(evt);
            }
        });
        getContentPane().add(cboTipo);
        cboTipo.setBounds(170, 68, 235, 26);

        jLabel3.setText("Código");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(20, 106, 145, 22);

        txtCodigo.setToolTipText("CIC-000 (regular) o INT-000 (intensivo)");
        getContentPane().add(txtCodigo);
        txtCodigo.setBounds(170, 104, 235, 26);

        jLabel4.setText("Nombre");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(20, 142, 145, 22);

        getContentPane().add(txtNombre);
        txtNombre.setBounds(170, 140, 235, 26);

        jLabel5.setText("Inicio (dd/mm/aaaa)");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(20, 178, 145, 22);

        getContentPane().add(txtInicio);
        txtInicio.setBounds(170, 176, 235, 26);

        jLabel6.setText("Fin (dd/mm/aaaa)");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(20, 214, 145, 22);

        getContentPane().add(txtFin);
        txtFin.setBounds(170, 212, 235, 26);

        jLabel7.setText("Costo base S/");
        getContentPane().add(jLabel7);
        jLabel7.setBounds(20, 250, 145, 22);

        txtCosto.setToolTipText("150 a 5000");
        getContentPane().add(txtCosto);
        txtCosto.setBounds(170, 248, 235, 26);

        jLabel8.setText("Modalidad");
        getContentPane().add(jLabel8);
        jLabel8.setBounds(20, 286, 145, 22);

        cboModalidad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "PRESENCIAL", "VIRTUAL" }));
        getContentPane().add(cboModalidad);
        cboModalidad.setBounds(170, 284, 235, 26);

        jLabel9.setText("Vacantes");
        getContentPane().add(jLabel9);
        jLabel9.setBounds(20, 322, 145, 22);

        txtVacantes.setToolTipText("10 a 45 presencial, hasta 200 virtual");
        getContentPane().add(txtVacantes);
        txtVacantes.setBounds(170, 320, 235, 26);

        lblEsp1.setText("Turno");
        getContentPane().add(lblEsp1);
        lblEsp1.setBounds(20, 358, 145, 22);

        cboEspecifico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "MANANA", "TARDE", "NOCHE" }));
        getContentPane().add(cboEspecifico);
        cboEspecifico.setBounds(170, 356, 235, 26);

        lblEsp2.setText("Meses de duración");
        getContentPane().add(lblEsp2);
        lblEsp2.setBounds(20, 394, 145, 22);

        getContentPane().add(txtEsp2);
        txtEsp2.setBounds(170, 392, 235, 26);

        lblEsp3.setText("Simulacros");
        getContentPane().add(lblEsp3);
        lblEsp3.setBounds(20, 430, 145, 22);

        getContentPane().add(txtEsp3);
        txtEsp3.setBounds(170, 428, 235, 26);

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

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(31, 56, 100));
        jLabel10.setText("Oferta académica");
        getContentPane().add(jLabel10);
        jLabel10.setBounds(430, 10, 147, 24);

        jLabel11.setText("Tipo");
        getContentPane().add(jLabel11);
        jLabel11.setBounds(745, 12, 35, 22);

        cboFiltroTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "REGULAR", "INTENSIVO" }));
        cboFiltroTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboFiltroTipoActionPerformed(evt);
            }
        });
        getContentPane().add(cboFiltroTipo);
        cboFiltroTipo.setBounds(780, 8, 140, 26);

        jLabel12.setText("Categoría");
        getContentPane().add(jLabel12);
        jLabel12.setBounds(935, 12, 65, 22);

        cboFiltroCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODAS", "BASICO", "INTERMEDIO", "PREMIUM" }));
        cboFiltroCategoria.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboFiltroCategoriaActionPerformed(evt);
            }
        });
        getContentPane().add(cboFiltroCategoria);
        cboFiltroCategoria.setBounds(1005, 8, 200, 26);

        tblCiclos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Tipo", "Nombre", "Modalidad", "Inicio", "Costo", "Categoría", "Cupos", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrCiclos.setViewportView(tblCiclos);

        getContentPane().add(scrCiclos);
        scrCiclos.setBounds(430, 42, 775, 370);

        lblImagen.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblImagen.setText("");
        getContentPane().add(lblImagen);
        lblImagen.setBounds(430, 425, 120, 120);

        lblDetalle.setText("Seleccione un ciclo de la tabla para ver su detalle, modificarlo o eliminarlo.");
        lblDetalle.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        getContentPane().add(lblDetalle);
        lblDetalle.setBounds(565, 422, 640, 130);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(90, 100, 120));
        jLabel13.setText("La categoría y el descuento los calcula cada tipo de ciclo (polimorfismo).");
        getContentPane().add(jLabel13);
        jLabel13.setBounds(430, 565, 700, 20);

        setBounds(0, 0, 1238, 650);
    }// </editor-fold>//GEN-END:initComponents

    private void cboTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTipoActionPerformed
        cambiarTipo();
    }//GEN-LAST:event_cboTipoActionPerformed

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

    private void cboFiltroTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboFiltroTipoActionPerformed
        filtrar();
    }//GEN-LAST:event_cboFiltroTipoActionPerformed

    private void cboFiltroCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboFiltroCategoriaActionPerformed
        filtrar();
    }//GEN-LAST:event_cboFiltroCategoriaActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JComboBox<String> cboEspecifico;
    private javax.swing.JComboBox<String> cboFiltroCategoria;
    private javax.swing.JComboBox<String> cboFiltroTipo;
    private javax.swing.JComboBox<String> cboModalidad;
    private javax.swing.JComboBox<String> cboTipo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblDetalle;
    private javax.swing.JLabel lblEsp1;
    private javax.swing.JLabel lblEsp2;
    private javax.swing.JLabel lblEsp3;
    private javax.swing.JLabel lblImagen;
    private javax.swing.JLabel lblModo;
    private javax.swing.JScrollPane scrCiclos;
    private javax.swing.JTable tblCiclos;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtCosto;
    private javax.swing.JTextField txtEsp2;
    private javax.swing.JTextField txtEsp3;
    private javax.swing.JTextField txtFin;
    private javax.swing.JTextField txtInicio;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtVacantes;
    // End of variables declaration//GEN-END:variables
}
