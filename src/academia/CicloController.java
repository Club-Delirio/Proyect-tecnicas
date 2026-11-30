package academia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * Controlador de ciclos: registrar, modificar, eliminar, buscar y listar los
 * ciclos regulares y los ciclos intensivos en la base de datos.
 *
 * Herencia en la base de datos: los datos comunes estan en la tabla ciclo y
 * los propios de cada tipo en ciclo_regular o ciclo_intensivo. Para leer un
 * ciclo completo se hace LEFT JOIN de ciclo con las dos tablas hijas.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class CicloController {

    // Columnas de un ciclo completo; el conteo de matriculados se hace con una subconsulta
    static final String COLUMNAS_CICLO = "c.codigo AS c_codigo, c.tipo_ciclo AS c_tipo, "
            + "c.nombre AS c_nombre, c.fec_inicio AS c_inicio, c.fec_fin AS c_fin, "
            + "c.costo_base AS c_costo, c.modalidad AS c_modalidad, c.vacantes AS c_vacantes, "
            + "r.turno, r.meses_duracion, r.nro_simulacros, "
            + "i.area, i.semanas_duracion, i.horas_diarias, "
            + "(SELECT COUNT(*) FROM matricula mx WHERE mx.ciclo_id = c.id) AS c_matriculados ";

    // Tabla padre unida (LEFT JOIN) con las dos tablas hijas: solo una de ellas tiene datos
    static final String FROM_CICLO = "FROM ciclo c "
            + "LEFT JOIN ciclo_regular r ON r.ciclo_id = c.id "
            + "LEFT JOIN ciclo_intensivo i ON i.ciclo_id = c.id ";

    static final String SELECT_CICLO = "SELECT " + COLUMNAS_CICLO + FROM_CICLO;

    /**
     * Arma el objeto de la clase hija que corresponde a la fila (upcasting a
     * Ciclo). La usan tambien los otros controladores del paquete.
     */
    static Ciclo leerCiclo(ResultSet res) throws SQLException {
        Ciclo c;
        if (res.getString("c_tipo").equals("REGULAR")) {
            CicloRegular cr = new CicloRegular();
            cr.setTurno(res.getString("turno"));
            cr.setMeses_duracion(res.getInt("meses_duracion"));
            cr.setNro_simulacros(res.getInt("nro_simulacros"));
            c = cr;
        } else {
            CicloIntensivo ci = new CicloIntensivo();
            ci.setArea(res.getString("area"));
            ci.setSemanas_duracion(res.getInt("semanas_duracion"));
            ci.setHoras_diarias(res.getInt("horas_diarias"));
            c = ci;
        }
        c.setCodigo(res.getString("c_codigo"));
        c.setNombre(res.getString("c_nombre"));
        c.cargarFechas(res.getDate("c_inicio").toLocalDate(), res.getDate("c_fin").toLocalDate());
        c.setCosto_base(res.getDouble("c_costo"));
        c.setModalidad(res.getString("c_modalidad"));
        c.setVacantes(res.getInt("c_vacantes"));
        c.setMatriculados(res.getInt("c_matriculados"));
        return c;
    }

    /**
     * Registra un ciclo nuevo. Inserta en la tabla padre y en la tabla hija
     * dentro de una TRANSACCION: si falla el segundo INSERT, se deshace el
     * primero (rollback) y la base de datos no queda a medias.
     */
    public boolean agregarCiclo(Ciclo nuevo_ciclo) {
        if (nuevo_ciclo == null || nuevo_ciclo.getCodigo() == null) {
            System.out.println("Error: el ciclo está incompleto");
            return false;
        }
        if (this.existeCodigo(nuevo_ciclo.getCodigo())) {
            System.out.println("Error: el código " + nuevo_ciclo.getCodigo() + " ya está registrado");
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            con.setAutoCommit(false);
            try {
                PreparedStatement sql = con.prepareStatement("INSERT INTO ciclo "
                        + "(codigo, tipo_ciclo, nombre, fec_inicio, fec_fin, costo_base, modalidad, vacantes) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
                sql.setString(1, nuevo_ciclo.getCodigo());
                sql.setString(2, nuevo_ciclo instanceof CicloRegular ? "REGULAR" : "INTENSIVO");
                sql.setString(3, nuevo_ciclo.getNombre());
                sql.setDate(4, Date.valueOf(nuevo_ciclo.getFec_inicio()));
                sql.setDate(5, Date.valueOf(nuevo_ciclo.getFec_fin()));
                sql.setDouble(6, nuevo_ciclo.getCosto_base());
                sql.setString(7, nuevo_ciclo.getModalidad());
                sql.setInt(8, nuevo_ciclo.getVacantes());
                sql.executeUpdate();
                ResultSet llaves = sql.getGeneratedKeys();
                llaves.next();
                int id = llaves.getInt(1);
                this.guardarDatosDelTipo(con, id, nuevo_ciclo, true);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al registrar el ciclo: " + e.getMessage());
            return false;
        }
    }

    // INSERT o UPDATE en la tabla hija segun el tipo real del objeto (downcasting)
    private void guardarDatosDelTipo(Connection con, int id, Ciclo c, boolean es_nuevo) throws SQLException {
        PreparedStatement sql;
        if (c instanceof CicloRegular) {
            CicloRegular cr = (CicloRegular) c;
            sql = con.prepareStatement(es_nuevo
                    ? "INSERT INTO ciclo_regular (turno, meses_duracion, nro_simulacros, ciclo_id) VALUES (?, ?, ?, ?)"
                    : "UPDATE ciclo_regular SET turno = ?, meses_duracion = ?, nro_simulacros = ? WHERE ciclo_id = ?");
            sql.setString(1, cr.getTurno());
            sql.setInt(2, cr.getMeses_duracion());
            sql.setInt(3, cr.getNro_simulacros());
        } else {
            CicloIntensivo ci = (CicloIntensivo) c;
            sql = con.prepareStatement(es_nuevo
                    ? "INSERT INTO ciclo_intensivo (area, semanas_duracion, horas_diarias, ciclo_id) VALUES (?, ?, ?, ?)"
                    : "UPDATE ciclo_intensivo SET area = ?, semanas_duracion = ?, horas_diarias = ? WHERE ciclo_id = ?");
            sql.setString(1, ci.getArea());
            sql.setInt(2, ci.getSemanas_duracion());
            sql.setInt(3, ci.getHoras_diarias());
        }
        sql.setInt(4, id);
        sql.executeUpdate();
    }

    /**
     * Modifica los datos de un ciclo existente (el codigo y el tipo no
     * cambian). Tambien usa una transaccion porque actualiza dos tablas.
     */
    public boolean modificarCiclo(Ciclo ciclo) {
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement buscar = con.prepareStatement("SELECT id FROM ciclo WHERE codigo = ?");
            buscar.setString(1, ciclo.getCodigo());
            ResultSet res = buscar.executeQuery();
            if (!res.next()) {
                System.out.println("Error: no existe el ciclo " + ciclo.getCodigo());
                return false;
            }
            int id = res.getInt("id");
            con.setAutoCommit(false);
            try {
                PreparedStatement sql = con.prepareStatement("UPDATE ciclo SET nombre = ?, fec_inicio = ?, "
                        + "fec_fin = ?, costo_base = ?, modalidad = ?, vacantes = ? WHERE id = ?");
                sql.setString(1, ciclo.getNombre());
                sql.setDate(2, Date.valueOf(ciclo.getFec_inicio()));
                sql.setDate(3, Date.valueOf(ciclo.getFec_fin()));
                sql.setDouble(4, ciclo.getCosto_base());
                sql.setString(5, ciclo.getModalidad());
                sql.setInt(6, ciclo.getVacantes());
                sql.setInt(7, id);
                sql.executeUpdate();
                this.guardarDatosDelTipo(con, id, ciclo, false);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al modificar el ciclo: " + e.getMessage());
            return false;
        }
    }

    /**
     * Elimina un ciclo solo si no tiene matriculas ni asistencias. La fila de
     * la tabla hija se borra sola (ON DELETE CASCADE).
     */
    public boolean eliminarCiclo(String codigo) {
        Ciclo c = this.buscarCiclo(codigo);
        if (c == null) {
            System.out.println("Error: no existe el ciclo " + codigo);
            return false;
        }
        if (c.getMatriculados() > 0) {
            System.out.println("Error: no se puede eliminar " + codigo + " porque tiene "
                    + c.getMatriculados() + " matrícula(s); anúlelas primero");
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement contar = con.prepareStatement("SELECT COUNT(*) FROM asistencia a "
                    + "INNER JOIN ciclo c ON c.id = a.ciclo_id WHERE c.codigo = ?");
            contar.setString(1, codigo);
            ResultSet res = contar.executeQuery();
            res.next();
            if (res.getInt(1) > 0) {
                System.out.println("Error: no se puede eliminar " + codigo + " porque tiene asistencias registradas");
                return false;
            }
            PreparedStatement sql = con.prepareStatement("DELETE FROM ciclo WHERE codigo = ?");
            sql.setString(1, codigo);
            return sql.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error de base de datos al eliminar el ciclo: " + e.getMessage());
            return false;
        }
    }

    // Ejecuta una consulta de ciclos y devuelve la lista de objetos
    private ArrayList<Ciclo> consultar(String condicion, Object... valores) {
        ArrayList<Ciclo> lista = new ArrayList();
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement(SELECT_CICLO + condicion);
            for (int i = 0; i < valores.length; i++) {
                sql.setObject(i + 1, valores[i]);
            }
            ResultSet res = sql.executeQuery();
            while (res.next()) {
                lista.add(leerCiclo(res));
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al listar los ciclos: " + e.getMessage());
        }
        return lista;
    }

    public ArrayList<Ciclo> listarCiclos() {
        return this.consultar("ORDER BY c.codigo");
    }

    /**
     * Sobrecarga: lista solo un tipo (REGULAR o INTENSIVO). Con TODOS devuelve
     * la oferta completa.
     */
    public ArrayList<Ciclo> listarCiclos(String tipo) {
        if (tipo == null || tipo.equalsIgnoreCase("TODOS")) {
            return this.listarCiclos();
        }
        return this.consultar("WHERE c.tipo_ciclo = ? ORDER BY c.codigo", tipo.toUpperCase());
    }

    // Sobrecarga: lista los ciclos cuyo costo base esta en el rango indicado
    public ArrayList<Ciclo> listarCiclos(double costo_minimo, double costo_maximo) {
        return this.consultar("WHERE c.costo_base BETWEEN ? AND ? ORDER BY c.costo_base",
                costo_minimo, costo_maximo);
    }

    /**
     * Lista por categoria (BASICO, INTERMEDIO o PREMIUM). La categoria la
     * calcula cada clase hija (polimorfismo), por eso se filtra en Java.
     */
    public ArrayList<Ciclo> listarPorCategoria(String categoria) {
        ArrayList<Ciclo> todos = this.listarCiclos();
        if (categoria == null || categoria.equalsIgnoreCase("TODAS")) {
            return todos;
        }
        ArrayList<Ciclo> filtrados = new ArrayList();
        for (Ciclo c : todos) {
            if (c.calcularCategoria().equalsIgnoreCase(categoria)) {
                filtrados.add(c);
            }
        }
        return filtrados;
    }

    // Busca un ciclo por su codigo; devuelve null si no existe
    public Ciclo buscarCiclo(String codigo) {
        if (codigo == null) {
            return null;
        }
        ArrayList<Ciclo> encontrados = this.consultar("WHERE c.codigo = ?", codigo.trim().toUpperCase());
        return encontrados.isEmpty() ? null : encontrados.get(0);
    }

    public boolean existeCodigo(String codigo) {
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("SELECT COUNT(*) FROM ciclo WHERE codigo = ?");
            sql.setString(1, codigo.trim().toUpperCase());
            ResultSet res = sql.executeQuery();
            res.next();
            return res.getInt(1) > 0;
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
            return false;
        }
    }

    // Vacantes libres de toda la oferta: suma de lo que le queda a cada ciclo
    public int contarVacantesLibres() {
        int libres = 0;
        for (Ciclo c : this.listarCiclos()) {
            libres = libres + c.vacantesDisponibles();
        }
        return libres;
    }

    public int contarPorTipo(String tipo) {
        return this.listarCiclos(tipo).size();
    }
}
