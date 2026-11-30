package academia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Controlador de matriculas: registrar (con su cronograma de cuotas), anular,
 * pagar cuotas, buscar, listar y calcular los indicadores del tablero.
 * Tambien guarda la campana de descuento vigente.
 *
 * Las consultas usan INNER JOIN entre matricula, estudiante, docente y ciclo,
 * y GROUP BY para los reportes.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class MatriculaController {
    private PersonaController personas = new PersonaController();
    private CicloController ciclos = new CicloController();

    // ======================= REGISTRAR =======================

    /**
     * Registra una matricula ya calculada. Comprueba vacantes y duplicado,
     * y en una TRANSACCION inserta la matricula y sus cuotas (las cuotas con
     * addBatch/executeBatch, como el INSERT multiple de la sesion 15).
     */
    public boolean agregarMatricula(Matricula nueva) {
        if (nueva == null || nueva.getEstudiante() == null || nueva.getTutor() == null
                || nueva.getCiclo() == null) {
            System.out.println("Error: la matrícula está incompleta");
            return false;
        }
        if (nueva.getCuotas().isEmpty()) {
            System.out.println("Error: primero calcule el precio de la matrícula");
            return false;
        }
        Ciclo ciclo = this.ciclos.buscarCiclo(nueva.getCiclo().getCodigo());
        if (ciclo == null || !ciclo.hayVacantes()) {
            System.out.println("Error: sin vacantes, el ciclo " + nueva.getCiclo().getCodigo()
                    + " ya está lleno o cerrado");
            return false;
        }
        if (this.existeMatricula(nueva.getEstudiante().getCodigo(), ciclo.getCodigo())) {
            System.out.println("Error: " + nueva.getEstudiante().getNombreCompleto()
                    + " ya está matriculado en " + ciclo.getCodigo());
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            con.setAutoCommit(false);
            try {
                String codigo = this.generarCodigo(con);
                PreparedStatement sql = con.prepareStatement("INSERT INTO matricula (codigo, fecha, "
                        + "estudiante_id, docente_id, ciclo_id, forma_pago, nro_cuotas, nombre_campana, "
                        + "desc_campana, monto_campana, monto_descuento, subtotal, recargo, precio_final, "
                        + "cuota_mensual) VALUES (?, ?, "
                        + "(SELECT persona_id FROM estudiante WHERE codigo = ?), "
                        + "(SELECT persona_id FROM docente WHERE codigo = ?), "
                        + "(SELECT id FROM ciclo WHERE codigo = ?), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                sql.setString(1, codigo);
                sql.setDate(2, Date.valueOf(nueva.getFecha()));
                sql.setString(3, nueva.getEstudiante().getCodigo());
                sql.setString(4, nueva.getTutor().getCodigo());
                sql.setString(5, ciclo.getCodigo());
                sql.setString(6, nueva.getForma_pago());
                sql.setInt(7, nueva.getNro_cuotas());
                sql.setString(8, nueva.getNombre_campana());
                sql.setDouble(9, nueva.getDesc_campana());
                sql.setDouble(10, nueva.getMonto_campana());
                sql.setDouble(11, nueva.getMonto_descuento());
                sql.setDouble(12, nueva.getSubtotal());
                sql.setDouble(13, nueva.getRecargo());
                sql.setDouble(14, nueva.getPrecio_final());
                sql.setDouble(15, nueva.getCuota_mensual());
                sql.executeUpdate();
                ResultSet llaves = sql.getGeneratedKeys();
                llaves.next();
                int id_matricula = llaves.getInt(1);

                PreparedStatement sql_cuota = con.prepareStatement("INSERT INTO cuota (matricula_id, numero, "
                        + "monto, fec_vencimiento, pagada) VALUES (?, ?, ?, ?, 0)");
                for (Cuota c : nueva.getCuotas()) {
                    sql_cuota.setInt(1, id_matricula);
                    sql_cuota.setInt(2, c.getNumero());
                    sql_cuota.setDouble(3, c.getMonto());
                    sql_cuota.setDate(4, Date.valueOf(c.getFec_vencimiento()));
                    sql_cuota.addBatch();
                }
                sql_cuota.executeBatch();
                con.commit();
                nueva.setCodigo(codigo);
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al registrar la matrícula: " + e.getMessage());
            return false;
        }
    }

    /**
     * Siguiente codigo correlativo MAT-001, MAT-002, ... Toma el numero mas
     * alto que exista; si un codigo tiene otro formato lo salta (try/catch).
     */
    private String generarCodigo(Connection con) throws SQLException {
        ResultSet res = con.prepareStatement("SELECT codigo FROM matricula").executeQuery();
        int mayor = 0;
        while (res.next()) {
            try {
                int numero = Integer.parseInt(res.getString("codigo").substring(4));
                if (numero > mayor) {
                    mayor = numero;
                }
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                // codigo con otro formato: no cuenta para el correlativo
            }
        }
        return String.format("MAT-%03d", mayor + 1);
    }

    // ======================= PAGAR Y ANULAR =======================

    /**
     * Paga una cuota con la fecha de hoy. Primero la valida el modelo (no se
     * paga dos veces) y despues se actualiza la base de datos.
     */
    public boolean registrarPagoCuota(String codigo_matricula, int numero) {
        Matricula m = this.buscarMatricula(codigo_matricula);
        if (m == null) {
            System.out.println("Error: no existe la matrícula " + codigo_matricula);
            return false;
        }
        if (!m.registrarPagoCuota(numero)) {
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("UPDATE cuota SET pagada = 1, fec_pago = ? "
                    + "WHERE numero = ? AND pagada = 0 "
                    + "AND matricula_id = (SELECT id FROM matricula WHERE codigo = ?)");
            sql.setDate(1, Date.valueOf(LocalDate.now()));
            sql.setInt(2, numero);
            sql.setString(3, codigo_matricula);
            return sql.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Error de base de datos al registrar el pago: " + e.getMessage());
            return false;
        }
    }

    /**
     * Anula (elimina) una matricula solo si no tiene cuotas pagadas. Sus
     * cuotas se borran solas por el ON DELETE CASCADE (composicion) y la
     * vacante vuelve al ciclo porque los matriculados se cuentan con COUNT.
     */
    public boolean eliminarMatricula(String codigo) {
        Matricula m = this.buscarMatricula(codigo);
        if (m == null) {
            System.out.println("Error: no existe la matrícula " + codigo);
            return false;
        }
        if (m.contarCuotasPagadas() > 0) {
            System.out.println("Error: no se puede anular " + codigo + " porque ya tiene "
                    + m.contarCuotasPagadas() + " cuota(s) pagada(s)");
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("DELETE FROM matricula WHERE codigo = ?");
            sql.setString(1, codigo);
            return sql.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error de base de datos al anular la matrícula: " + e.getMessage());
            return false;
        }
    }

    // ======================= BUSCAR Y LISTAR =======================

    /**
     * Lee las matriculas que cumplen la condicion. Primero carga los
     * catalogos (estudiantes, docentes y ciclos) en HashMap por codigo; luego
     * un SELECT con INNER JOIN indica que estudiante, tutor y ciclo tiene cada
     * matricula; al final se leen las cuotas y cada matricula las crea.
     */
    private ArrayList<Matricula> consultar(String condicion, Object... valores) {
        ArrayList<Matricula> lista = new ArrayList();
        HashMap<String, Estudiante> estudiantes = new HashMap();
        for (Estudiante e : this.personas.listarEstudiantes()) {
            estudiantes.put(e.getCodigo(), e);
        }
        HashMap<String, Docente> docentes = new HashMap();
        for (Docente d : this.personas.listarDocentes()) {
            docentes.put(d.getCodigo(), d);
        }
        HashMap<String, Ciclo> catalogo = new HashMap();
        for (Ciclo c : this.ciclos.listarCiclos()) {
            catalogo.put(c.getCodigo(), c);
        }
        HashMap<String, Matricula> por_codigo = new HashMap();
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("SELECT m.codigo, m.fecha, m.forma_pago, "
                    + "m.nro_cuotas, m.nombre_campana, m.desc_campana, m.monto_campana, m.monto_descuento, "
                    + "m.subtotal, m.recargo, m.precio_final, m.cuota_mensual, "
                    + "e.codigo AS cod_estudiante, d.codigo AS cod_docente, c.codigo AS cod_ciclo "
                    + "FROM matricula m "
                    + "INNER JOIN estudiante e ON e.persona_id = m.estudiante_id "
                    + "INNER JOIN docente d ON d.persona_id = m.docente_id "
                    + "INNER JOIN ciclo c ON c.id = m.ciclo_id " + condicion);
            for (int i = 0; i < valores.length; i++) {
                sql.setObject(i + 1, valores[i]);
            }
            ResultSet res = sql.executeQuery();
            while (res.next()) {
                Matricula m = new Matricula(estudiantes.get(res.getString("cod_estudiante")),
                        docentes.get(res.getString("cod_docente")),
                        catalogo.get(res.getString("cod_ciclo")), null);
                m.setCodigo(res.getString("codigo"));
                m.setFecha(res.getDate("fecha").toLocalDate());
                m.setForma_pago(res.getString("forma_pago"));
                if (m.getForma_pago().equals("FRACCIONADO")) {
                    m.setNro_cuotas(res.getInt("nro_cuotas"));
                }
                m.cargarCampana(res.getString("nombre_campana"), res.getDouble("desc_campana"));
                m.cargarMontos(res.getDouble("monto_campana"), res.getDouble("monto_descuento"),
                        res.getDouble("subtotal"), res.getDouble("recargo"),
                        res.getDouble("precio_final"), res.getDouble("cuota_mensual"));
                lista.add(m);
                por_codigo.put(m.getCodigo(), m);
            }
            ResultSet cuotas = con.prepareStatement("SELECT m.codigo AS cod_matricula, q.numero, q.monto, "
                    + "q.fec_vencimiento, q.pagada, q.fec_pago FROM cuota q "
                    + "INNER JOIN matricula m ON m.id = q.matricula_id ORDER BY m.codigo, q.numero").executeQuery();
            while (cuotas.next()) {
                Matricula m = por_codigo.get(cuotas.getString("cod_matricula"));
                if (m != null) {
                    Date pago = cuotas.getDate("fec_pago");
                    m.agregarCuotaGuardada(cuotas.getInt("numero"), cuotas.getDouble("monto"),
                            cuotas.getDate("fec_vencimiento").toLocalDate(), cuotas.getBoolean("pagada"),
                            pago == null ? null : pago.toLocalDate());
                }
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al listar las matrículas: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<Matricula> listarMatriculas() {
        return this.consultar("ORDER BY m.codigo");
    }

    // Sobrecarga: solo las matriculas con esa forma de pago (CONTADO o FRACCIONADO)
    public ArrayList<Matricula> listarMatriculas(String forma_pago) {
        return this.consultar("WHERE m.forma_pago = ? ORDER BY m.codigo", forma_pago.toUpperCase());
    }

    // Sobrecarga: solo las matriculas de un ciclo
    public ArrayList<Matricula> listarMatriculas(Ciclo ciclo) {
        return this.consultar("WHERE c.codigo = ? ORDER BY m.codigo", ciclo.getCodigo());
    }

    public Matricula buscarMatricula(String codigo) {
        if (codigo == null) {
            return null;
        }
        ArrayList<Matricula> lista = this.consultar("WHERE m.codigo = ?", codigo.trim().toUpperCase());
        return lista.isEmpty() ? null : lista.get(0);
    }

    // true si el estudiante ya esta matriculado en el ciclo (consulta con JOIN y filtro)
    public boolean existeMatricula(String codigo_estudiante, String codigo_ciclo) {
        return this.numero("SELECT COUNT(*) FROM matricula m "
                + "INNER JOIN estudiante e ON e.persona_id = m.estudiante_id "
                + "INNER JOIN ciclo c ON c.id = m.ciclo_id WHERE e.codigo = ? AND c.codigo = ?",
                codigo_estudiante, codigo_ciclo) > 0;
    }

    // ======================= CAMPANA DE DESCUENTO =======================

    // Guarda una campana nueva; desde ese momento es la vigente
    public boolean registrarCampana(Campana campana) {
        if (campana == null || campana.getNombre() == null) {
            System.out.println("Error: la campaña está incompleta");
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("INSERT INTO campana (nombre, descuento, fec_registro) "
                    + "VALUES (?, ?, ?)");
            sql.setString(1, campana.getNombre());
            sql.setDouble(2, campana.getDescuento());
            sql.setDate(3, Date.valueOf(LocalDate.now()));
            return sql.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Error de base de datos al guardar la campaña: " + e.getMessage());
            return false;
        }
    }

    // La campana vigente es la ultima registrada (la de id mas alto).
    // Se busca con una subconsulta MAX(id).
    public Campana obtenerCampanaVigente() {
        try (Connection con = new Conexion().conectar()) {
            ResultSet res = con.prepareStatement("SELECT nombre, descuento FROM campana "
                    + "WHERE id = (SELECT MAX(id) FROM campana)").executeQuery();
            if (res.next()) {
                return new Campana(res.getString("nombre"), res.getDouble("descuento"));
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al leer la campaña: " + e.getMessage());
        }
        return new Campana("SIN CAMPANA", 0);
    }

    // ======================= INDICADORES Y REPORTES =======================

    // Ejecuta una consulta que devuelve un solo numero
    private double numero(String consulta, Object... valores) {
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement(consulta);
            for (int i = 0; i < valores.length; i++) {
                sql.setObject(i + 1, valores[i]);
            }
            ResultSet res = sql.executeQuery();
            res.next();
            return res.getDouble(1);
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
            return 0;
        }
    }

    public int getCantidad() {
        return (int) this.numero("SELECT COUNT(*) FROM matricula");
    }

    public double calcularIngresoTotal() {
        return this.numero("SELECT COALESCE(SUM(precio_final), 0) FROM matricula");
    }

    // Suma de las cuotas pagadas
    public double calcularMontoRecaudado() {
        return this.numero("SELECT COALESCE(SUM(monto), 0) FROM cuota WHERE pagada = 1");
    }

    public double calcularSaldoPorCobrar() {
        return Math.round((this.calcularIngresoTotal() - this.calcularMontoRecaudado()) * 100) / 100.0;
    }

    public double calcularTotalDescuentos() {
        return this.numero("SELECT COALESCE(SUM(monto_campana + monto_descuento), 0) FROM matricula");
    }

    public double calcularTotalRecargos() {
        return this.numero("SELECT COALESCE(SUM(recargo), 0) FROM matricula");
    }

    public int contarPorFormaPago(String forma_pago) {
        return (int) this.numero("SELECT COUNT(*) FROM matricula WHERE forma_pago = ?", forma_pago);
    }

    // Matriculas de un tipo de ciclo (REGULAR o INTENSIVO): JOIN con ciclo
    public int contarPorTipo(String tipo_ciclo) {
        return (int) this.numero("SELECT COUNT(*) FROM matricula m INNER JOIN ciclo c ON c.id = m.ciclo_id "
                + "WHERE c.tipo_ciclo = ?", tipo_ciclo);
    }

    /**
     * Reporte por ciclo para el grafico de barras: LEFT JOIN de ciclo con
     * matricula y GROUP BY. Cada fila tiene: codigo, nombre, vacantes,
     * cantidad de matriculas e ingreso del ciclo.
     */
    public ArrayList<Object[]> reportePorCiclo() {
        ArrayList<Object[]> filas = new ArrayList();
        try (Connection con = new Conexion().conectar()) {
            ResultSet res = con.prepareStatement("SELECT c.codigo, c.nombre, c.vacantes, "
                    + "COUNT(m.id) AS matriculas, COALESCE(SUM(m.precio_final), 0) AS ingreso "
                    + "FROM ciclo c LEFT JOIN matricula m ON m.ciclo_id = c.id "
                    + "GROUP BY c.id, c.codigo, c.nombre, c.vacantes ORDER BY c.codigo").executeQuery();
            while (res.next()) {
                filas.add(new Object[]{res.getString("codigo"), res.getString("nombre"),
                    res.getInt("vacantes"), res.getInt("matriculas"), res.getDouble("ingreso")});
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos en el reporte por ciclo: " + e.getMessage());
        }
        return filas;
    }
}
