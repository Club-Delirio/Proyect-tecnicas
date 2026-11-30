package academia;

import java.io.File;
import java.util.ArrayList;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.HBox;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana de reportes: indicadores del periodo, graficos y el historial de
 * matriculas con exportacion a CSV. Los graficos son de JavaFX (BarChart y
 * PieChart, practica de graficos) dentro de un JFXPanel, que es un panel de
 * Swing que puede mostrar una escena de JavaFX.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class FrmReportes extends javax.swing.JInternalFrame implements Refrescable {
    private VentanaPrincipal principal;
    private ArrayList<Matricula> historial = new ArrayList<>();
    private JFXPanel panelFx;
    private BarChart<String, Number> grafMatriculas, grafIngresos;
    private PieChart grafPago;

    public FrmReportes(VentanaPrincipal principal) {
        this.principal = principal;
        initComponents();
        FormularioBase.prepararTabla(tblHistorial, 80, 90, 230, 230, 100, 110, 110, 110);
        this.crearGraficos();
    }

    // Crea los tres graficos de JavaFX dentro del panel pnlGraficos del formulario
    private void crearGraficos() {
        if (!Sonido.hayJavaFX()) {
            javax.swing.JLabel aviso = new javax.swing.JLabel("Los gráficos necesitan JavaFX (revise la librería JavaFx24 y las VM Options).");
            aviso.setBounds(10, 10, 800, 24);
            pnlGraficos.add(aviso);
            return;
        }
        panelFx = new JFXPanel();
        panelFx.setBounds(0, 0, pnlGraficos.getWidth(), pnlGraficos.getHeight());
        pnlGraficos.add(panelFx);
        Platform.runLater(() -> {
            grafMatriculas = new BarChart<>(new CategoryAxis(), new NumberAxis());
            grafMatriculas.setTitle("Matrículas y vacantes por ciclo");
            grafMatriculas.setAnimated(false);
            grafMatriculas.setPrefSize(470, 290);
            grafIngresos = new BarChart<>(new CategoryAxis(), new NumberAxis());
            grafIngresos.setTitle("Ingresos por ciclo (S/)");
            grafIngresos.setAnimated(false);
            grafIngresos.setLegendVisible(false);
            grafIngresos.setPrefSize(400, 290);
            grafPago = new PieChart();
            grafPago.setTitle("Forma de pago");
            grafPago.setAnimated(false);
            grafPago.setLabelsVisible(false);
            grafPago.setPrefSize(305, 290);
            HBox fila = new HBox(5, grafMatriculas, grafIngresos, grafPago);
            fila.setStyle("-fx-background-color: white;");
            panelFx.setScene(new Scene(fila));
        });
    }

    @Override
    public void refrescar() {
        MatriculaController matriculas = principal.getMatriculas();
        int vacantes = 0, ocupadas = 0;
        for (Ciclo c : principal.getCiclos().listarCiclos()) {
            vacantes = vacantes + c.getVacantes();
            ocupadas = ocupadas + c.getMatriculados();
        }
        double ingreso = matriculas.calcularIngresoTotal();
        double planilla = principal.getPersonas().calcularPlanillaDocente();
        lblMatriculasR.setText(String.valueOf(matriculas.getCantidad()));
        lblIngreso.setText(FormularioBase.soles(ingreso));
        lblRecaudado.setText(FormularioBase.soles(matriculas.calcularMontoRecaudado()));
        lblPorCobrar.setText(FormularioBase.soles(matriculas.calcularSaldoPorCobrar()));
        lblOcupacion.setText(vacantes == 0 ? "0%" : String.format("%.1f%%", ocupadas * 100.0 / vacantes));
        lblPlanilla.setText(FormularioBase.soles(planilla));
        lblNeto.setText(FormularioBase.soles(ingreso - planilla));
        lblRiesgo.setText(principal.getAsistencias().contarEnRiesgo() + " estud.");
        lblFinanzas.setText("Descuentos otorgados: " + FormularioBase.soles(matriculas.calcularTotalDescuentos())
                + "    Recargos por fraccionamiento: " + FormularioBase.soles(matriculas.calcularTotalRecargos())
                + "    Ciclos regulares: " + matriculas.contarPorTipo("REGULAR")
                + "    Ciclos intensivos: " + matriculas.contarPorTipo("INTENSIVO")
                + "    Ocupación: " + ocupadas + "/" + vacantes);

        DefaultTableModel modelo = (DefaultTableModel) tblHistorial.getModel();
        modelo.setRowCount(0);
        historial = matriculas.listarMatriculas();
        for (Matricula m : historial) {
            modelo.addRow(new Object[]{m.getCodigo(), m.getFecha(), m.getEstudiante().getNombreEnNomina(),
                m.getCiclo().getCodigo() + " " + m.getCiclo().getNombre(), m.getForma_pago(),
                FormularioBase.soles(m.getPrecio_final()), FormularioBase.soles(m.calcularMontoPagado()),
                FormularioBase.soles(m.calcularSaldoPendiente())});
        }
        // Los datos se leen aqui (base de datos) y se pasan a JavaFX para dibujar
        ArrayList<Object[]> por_ciclo = matriculas.reportePorCiclo(); // LEFT JOIN y GROUP BY
        int contado = matriculas.contarPorFormaPago("CONTADO");
        int fraccionado = matriculas.contarPorFormaPago("FRACCIONADO");
        if (panelFx != null) {
            Platform.runLater(() -> this.dibujarGraficos(por_ciclo, contado, fraccionado));
        }
    }

    private void dibujarGraficos(ArrayList<Object[]> por_ciclo, int contado, int fraccionado) {
        if (grafMatriculas == null) {
            return;
        }
        XYChart.Series<String, Number> serie_matriculas = new XYChart.Series<>();
        serie_matriculas.setName("Matriculados");
        XYChart.Series<String, Number> serie_vacantes = new XYChart.Series<>();
        serie_vacantes.setName("Vacantes");
        XYChart.Series<String, Number> serie_ingresos = new XYChart.Series<>();
        serie_ingresos.setName("Ingreso");
        for (Object[] fila : por_ciclo) {
            String ciclo = (String) fila[0];
            serie_matriculas.getData().add(new XYChart.Data<>(ciclo, (Integer) fila[3]));
            serie_vacantes.getData().add(new XYChart.Data<>(ciclo, (Integer) fila[2]));
            serie_ingresos.getData().add(new XYChart.Data<>(ciclo, (Double) fila[4]));
        }
        grafMatriculas.getData().clear();
        grafMatriculas.getData().add(serie_matriculas);
        grafMatriculas.getData().add(serie_vacantes);
        grafIngresos.getData().clear();
        grafIngresos.getData().add(serie_ingresos);
        grafPago.getData().clear();
        grafPago.getData().add(new PieChart.Data("Contado (" + contado + ")", contado));
        grafPago.getData().add(new PieChart.Data("Fraccionado (" + fraccionado + ")", fraccionado));
    }

    private void actualizar() {
        Sonido.reproducir("click");
        this.refrescar();
        principal.setEstado("Reportes actualizados con los datos de la base de datos");
    }

    // Guarda el historial de matriculas en un CSV
    private void exportar() {
        File archivo = VentanaPrincipal.elegirArchivoCSV(this);
        if (archivo == null) {
            return;
        }
        FormularioBase.iniciarValidacion();
        boolean guardado = ReporteCSV.exportar(historial, ReporteCSV.CABECERA_MATRICULAS, archivo);
        String errores = FormularioBase.terminarValidacion();
        if (!guardado) {
            FormularioBase.mostrarError(this, errores);
            return;
        }
        FormularioBase.mostrarMensaje(this, "Reporte guardado en:\n" + archivo.getAbsolutePath());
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
        btnActualizar = new javax.swing.JButton();
        btnExportar = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        lblMatriculasR = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblIngreso = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblRecaudado = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        lblPorCobrar = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        lblOcupacion = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        lblPlanilla = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lblNeto = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        lblRiesgo = new javax.swing.JLabel();
        pnlGraficos = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        lblFinanzas = new javax.swing.JLabel();
        scrHistorial = new javax.swing.JScrollPane();
        tblHistorial = new javax.swing.JTable();

        setClosable(true);
        setIconifiable(true);
        setTitle("Reportes y gráficos");
        getContentPane().setLayout(null);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(31, 56, 100));
        jLabel1.setText("Indicadores del periodo");
        getContentPane().add(jLabel1);
        jLabel1.setBounds(20, 10, 207, 24);

        btnActualizar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnActualizar.setForeground(new java.awt.Color(31, 56, 100));
        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnActualizarActionPerformed(evt);
            }
        });
        getContentPane().add(btnActualizar);
        btnActualizar.setBounds(950, 6, 120, 32);

        btnExportar.setText("Exportar CSV");
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });
        getContentPane().add(btnExportar);
        btnExportar.setBounds(1080, 6, 125, 32);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(90, 100, 120));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Matrículas");
        getContentPane().add(jLabel2);
        jLabel2.setBounds(20, 44, 140, 20);

        lblMatriculasR.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblMatriculasR.setForeground(new java.awt.Color(31, 56, 100));
        lblMatriculasR.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMatriculasR.setText("-");
        getContentPane().add(lblMatriculasR);
        lblMatriculasR.setBounds(20, 66, 140, 40);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(90, 100, 120));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Ingreso total");
        getContentPane().add(jLabel3);
        jLabel3.setBounds(168, 44, 140, 20);

        lblIngreso.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblIngreso.setForeground(new java.awt.Color(31, 56, 100));
        lblIngreso.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIngreso.setText("-");
        getContentPane().add(lblIngreso);
        lblIngreso.setBounds(168, 66, 140, 40);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(90, 100, 120));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Recaudado");
        getContentPane().add(jLabel4);
        jLabel4.setBounds(316, 44, 140, 20);

        lblRecaudado.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblRecaudado.setForeground(new java.awt.Color(31, 56, 100));
        lblRecaudado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblRecaudado.setText("-");
        getContentPane().add(lblRecaudado);
        lblRecaudado.setBounds(316, 66, 140, 40);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(90, 100, 120));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Por cobrar");
        getContentPane().add(jLabel5);
        jLabel5.setBounds(464, 44, 140, 20);

        lblPorCobrar.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblPorCobrar.setForeground(new java.awt.Color(31, 56, 100));
        lblPorCobrar.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPorCobrar.setText("-");
        getContentPane().add(lblPorCobrar);
        lblPorCobrar.setBounds(464, 66, 140, 40);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(90, 100, 120));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setText("Ocupación");
        getContentPane().add(jLabel6);
        jLabel6.setBounds(612, 44, 140, 20);

        lblOcupacion.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblOcupacion.setForeground(new java.awt.Color(31, 56, 100));
        lblOcupacion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblOcupacion.setText("-");
        getContentPane().add(lblOcupacion);
        lblOcupacion.setBounds(612, 66, 140, 40);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(90, 100, 120));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel7.setText("Planilla docente");
        getContentPane().add(jLabel7);
        jLabel7.setBounds(760, 44, 140, 20);

        lblPlanilla.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblPlanilla.setForeground(new java.awt.Color(31, 56, 100));
        lblPlanilla.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPlanilla.setText("-");
        getContentPane().add(lblPlanilla);
        lblPlanilla.setBounds(760, 66, 140, 40);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(90, 100, 120));
        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel8.setText("Resultado neto");
        getContentPane().add(jLabel8);
        jLabel8.setBounds(908, 44, 140, 20);

        lblNeto.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblNeto.setForeground(new java.awt.Color(31, 56, 100));
        lblNeto.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNeto.setText("-");
        getContentPane().add(lblNeto);
        lblNeto.setBounds(908, 66, 140, 40);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(90, 100, 120));
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("En riesgo");
        getContentPane().add(jLabel9);
        jLabel9.setBounds(1056, 44, 140, 20);

        lblRiesgo.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblRiesgo.setForeground(new java.awt.Color(31, 56, 100));
        lblRiesgo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblRiesgo.setText("-");
        getContentPane().add(lblRiesgo);
        lblRiesgo.setBounds(1056, 66, 140, 40);

        pnlGraficos.setLayout(null);

        getContentPane().add(pnlGraficos);
        pnlGraficos.setBounds(20, 112, 1185, 292);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(31, 56, 100));
        jLabel10.setText("Historial de matrículas");
        getContentPane().add(jLabel10);
        jLabel10.setBounds(20, 410, 207, 24);

        lblFinanzas.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblFinanzas.setForeground(new java.awt.Color(90, 100, 120));
        lblFinanzas.setText("-");
        getContentPane().add(lblFinanzas);
        lblFinanzas.setBounds(230, 412, 975, 20);

        tblHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Código", "Fecha", "Estudiante", "Ciclo", "Pago", "Precio final", "Pagado", "Saldo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrHistorial.setViewportView(tblHistorial);

        getContentPane().add(scrHistorial);
        scrHistorial.setBounds(20, 436, 1185, 165);

        setBounds(0, 0, 1238, 650);
    }// </editor-fold>//GEN-END:initComponents

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        actualizar();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        exportar();
    }//GEN-LAST:event_btnExportarActionPerformed
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnExportar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblFinanzas;
    private javax.swing.JLabel lblIngreso;
    private javax.swing.JLabel lblMatriculasR;
    private javax.swing.JLabel lblNeto;
    private javax.swing.JLabel lblOcupacion;
    private javax.swing.JLabel lblPlanilla;
    private javax.swing.JLabel lblPorCobrar;
    private javax.swing.JLabel lblRecaudado;
    private javax.swing.JLabel lblRiesgo;
    private javax.swing.JPanel pnlGraficos;
    private javax.swing.JScrollPane scrHistorial;
    private javax.swing.JTable tblHistorial;
    // End of variables declaration//GEN-END:variables
}
