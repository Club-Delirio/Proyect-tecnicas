package academia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Controlador de personas: registrar, modificar, eliminar, buscar y listar
 * estudiantes, docentes y apoderados en la base de datos (CRUD con JDBC).
 *
 * Herencia en la base de datos: los datos comunes estan en la tabla persona
 * y los propios en estudiante, docente o apoderado; para leer a una persona
 * completa se hace INNER JOIN entre la tabla padre y la tabla hija.
 *
 * El apoderado se guarda junto con su estudiante, en la misma transaccion:
 * si su documento ya esta registrado como apoderado (por ejemplo, de un
 * hermano) se reutiliza y se actualizan sus datos; si no, se crea.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class PersonaController {

    private static final String SELECT_ESTUDIANTE = "SELECT p.tipo_doc, p.nro_doc, p.nombres, "
            + "p.ape_paterno, p.ape_materno, p.telefono, e.codigo, e.fec_nacimiento, e.colegio, "
            + "e.carrera_objetivo, e.fec_ultima_visita, "
            + "pa.tipo_doc AS a_tipo_doc, pa.nro_doc AS a_nro_doc, pa.nombres AS a_nombres, "
            + "pa.ape_paterno AS a_ape_paterno, pa.ape_materno AS a_ape_materno, pa.telefono AS a_telefono, "
            + "a.parentesco AS a_parentesco, a.correo AS a_correo "
            + "FROM persona p INNER JOIN estudiante e ON e.persona_id = p.id "
            + "LEFT JOIN apoderado a ON a.persona_id = e.apoderado_id "
            + "LEFT JOIN persona pa ON pa.id = a.persona_id ";

    private static final String SELECT_APODERADO = "SELECT p.tipo_doc, p.nro_doc, p.nombres, "
            + "p.ape_paterno, p.ape_materno, p.telefono, a.parentesco, a.correo "
            + "FROM persona p INNER JOIN apoderado a ON a.persona_id = p.id ";

    // Las tutorias y el monto gestionado se calculan con subconsultas sobre matricula
    private static final String SELECT_DOCENTE = "SELECT p.tipo_doc, p.nro_doc, p.nombres, "
            + "p.ape_paterno, p.ape_materno, p.telefono, d.codigo, d.especialidad, d.tarifa_hora, "
            + "d.bonificacion, d.horas_dictadas, "
            + "(SELECT COUNT(*) FROM matricula m WHERE m.docente_id = p.id) AS tutorias, "
            + "(SELECT COALESCE(SUM(m.precio_final), 0) FROM matricula m WHERE m.docente_id = p.id) AS monto "
            + "FROM persona p INNER JOIN docente d ON d.persona_id = p.id ";

    // ======================= REGISTRAR =======================

    /**
     * Registra un estudiante: guarda su apoderado (si tiene), luego hace
     * INSERT en persona y en estudiante con el id generado, todo dentro de
     * una transaccion (commit o rollback).
     */
    public boolean agregarEstudiante(Estudiante nuevo) {
        if (!this.puedeRegistrar(nuevo, nuevo.getCodigo())) {
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            con.setAutoCommit(false);
            try {
                Integer apoderado_id = this.guardarApoderado(con, nuevo.getApoderado());
                int id = this.insertarPersona(con, nuevo, "ESTUDIANTE");
                PreparedStatement sql = con.prepareStatement("INSERT INTO estudiante (persona_id, codigo, "
                        + "fec_nacimiento, colegio, carrera_objetivo, apoderado_id, fec_ultima_visita) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)");
                sql.setInt(1, id);
                sql.setString(2, nuevo.getCodigo());
                sql.setDate(3, Date.valueOf(nuevo.getFec_nacimiento()));
                sql.setString(4, nuevo.getColegio());
                sql.setString(5, nuevo.getCarrera_objetivo());
                sql.setObject(6, apoderado_id, java.sql.Types.INTEGER);
                sql.setDate(7, Date.valueOf(nuevo.getFec_ultima_visita()));
                sql.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } catch (IllegalArgumentException e) { // el apoderado no se pudo guardar
                con.rollback();
                System.out.println(e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al registrar el estudiante: " + e.getMessage());
            return false;
        }
    }

    // Registra un docente: INSERT en persona y en docente, en una transaccion
    public boolean agregarDocente(Docente nuevo) {
        if (!this.puedeRegistrar(nuevo, nuevo.getCodigo())) {
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            con.setAutoCommit(false);
            try {
                int id = this.insertarPersona(con, nuevo, "DOCENTE");
                PreparedStatement sql = con.prepareStatement("INSERT INTO docente (persona_id, codigo, "
                        + "especialidad, tarifa_hora, bonificacion, horas_dictadas) VALUES (?, ?, ?, ?, ?, ?)");
                sql.setInt(1, id);
                sql.setString(2, nuevo.getCodigo());
                sql.setString(3, nuevo.getEspecialidad());
                sql.setDouble(4, nuevo.getTarifa_hora());
                sql.setDouble(5, nuevo.getBonificacion());
                sql.setInt(6, nuevo.getHoras_dictadas());
                sql.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al registrar el docente: " + e.getMessage());
            return false;
        }
    }

    // El documento y el codigo no deben estar registrados (no se duplican personas)
    private boolean puedeRegistrar(Persona nueva, String codigo) {
        if (nueva == null || nueva.getNro_doc() == null || codigo == null) {
            System.out.println("Error: los datos de la persona están incompletos");
            return false;
        }
        Persona existente = this.buscarPorDocumento(nueva.getNro_doc());
        if (existente != null) {
            System.out.println("Error: el documento " + nueva.getNro_doc() + " ya está registrado ("
                    + existente.getNombreCompleto() + ")");
            return false;
        }
        if (this.existeCodigo(codigo)) {
            System.out.println("Error: el código " + codigo + " ya pertenece a otra persona");
            return false;
        }
        return true;
    }

    // INSERT en la tabla padre; devuelve el id autoincremental que genero MySQL
    private int insertarPersona(Connection con, Persona p, String tipo_persona) throws SQLException {
        PreparedStatement sql = con.prepareStatement("INSERT INTO persona (tipo_doc, nro_doc, nombres, "
                + "ape_paterno, ape_materno, telefono, tipo_persona) VALUES (?, ?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS);
        sql.setString(1, p.getTipo_doc());
        sql.setString(2, p.getNro_doc());
        sql.setString(3, p.getNombres());
        sql.setString(4, p.getApe_paterno());
        sql.setString(5, p.getApe_materno());
        sql.setString(6, p.getTelefono());
        sql.setString(7, tipo_persona);
        sql.executeUpdate();
        ResultSet llaves = sql.getGeneratedKeys();
        llaves.next();
        return llaves.getInt(1);
    }

    /**
     * Guarda el apoderado y devuelve su id (null si el estudiante no tiene).
     * Si el documento ya pertenece a un apoderado, actualiza sus datos y lo
     * reutiliza (hermanos con el mismo apoderado). Si pertenece a un
     * estudiante o a un docente no se acepta. Usa la conexion de la
     * transaccion del estudiante: si algo falla, se deshace todo.
     */
    private Integer guardarApoderado(Connection con, Apoderado a) throws SQLException {
        if (a == null) {
            return null;
        }
        PreparedStatement buscar = con.prepareStatement("SELECT id, tipo_persona FROM persona WHERE nro_doc = ?");
        buscar.setString(1, a.getNro_doc());
        ResultSet res = buscar.executeQuery();
        if (res.next()) {
            int id = res.getInt("id");
            String tipo = res.getString("tipo_persona");
            if (!tipo.equals("APODERADO")) {
                throw new IllegalArgumentException("Error: el documento del apoderado " + a.getNro_doc()
                        + " ya pertenece a un " + tipo.toLowerCase() + "; el apoderado debe ser otra persona");
            }
            this.actualizarPersona(con, a, id);
            PreparedStatement sql = con.prepareStatement("UPDATE apoderado SET parentesco = ?, correo = ? WHERE persona_id = ?");
            sql.setString(1, a.getParentesco());
            sql.setString(2, a.getCorreo());
            sql.setInt(3, id);
            sql.executeUpdate();
            return id;
        }
        int id = this.insertarPersona(con, a, "APODERADO");
        PreparedStatement sql = con.prepareStatement("INSERT INTO apoderado (persona_id, parentesco, correo) VALUES (?, ?, ?)");
        sql.setInt(1, id);
        sql.setString(2, a.getParentesco());
        sql.setString(3, a.getCorreo());
        sql.executeUpdate();
        return id;
    }

    /**
     * Borra a los apoderados que ya no tienen ningun estudiante a su cargo
     * (por ejemplo, despues de eliminar al estudiante o de cambiarle el
     * apoderado). La fila de apoderado se borra en cascada con la de persona.
     */
    private void borrarApoderadosSinEstudiantes(Connection con) throws SQLException {
        con.prepareStatement("DELETE FROM persona WHERE tipo_persona = 'APODERADO' AND id NOT IN "
                + "(SELECT apoderado_id FROM estudiante WHERE apoderado_id IS NOT NULL)").executeUpdate();
    }

    // ======================= MODIFICAR =======================

    /**
     * Modifica los datos del estudiante que tiene ese codigo (el codigo no
     * cambia). Actualiza persona y estudiante en una transaccion.
     */
    public boolean modificarEstudiante(Estudiante e) {
        try (Connection con = new Conexion().conectar()) {
            int id = this.idPorCodigo(con, "estudiante", e.getCodigo());
            if (id < 0 || !this.documentoLibre(con, e.getNro_doc(), id)) {
                return false;
            }
            con.setAutoCommit(false);
            try {
                this.actualizarPersona(con, e, id);
                Integer apoderado_id = this.guardarApoderado(con, e.getApoderado());
                PreparedStatement sql = con.prepareStatement("UPDATE estudiante SET fec_nacimiento = ?, "
                        + "colegio = ?, carrera_objetivo = ?, apoderado_id = ? WHERE persona_id = ?");
                sql.setDate(1, Date.valueOf(e.getFec_nacimiento()));
                sql.setString(2, e.getColegio());
                sql.setString(3, e.getCarrera_objetivo());
                sql.setObject(4, apoderado_id, java.sql.Types.INTEGER);
                sql.setInt(5, id);
                sql.executeUpdate();
                this.borrarApoderadosSinEstudiantes(con);
                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } catch (IllegalArgumentException ex) { // el apoderado no se pudo guardar
                con.rollback();
                System.out.println(ex.getMessage());
                return false;
            }
        } catch (SQLException ex) {
            System.out.println("Error de base de datos al modificar el estudiante: " + ex.getMessage());
            return false;
        }
    }

    // Modifica los datos del docente que tiene ese codigo (el codigo no cambia)
    public boolean modificarDocente(Docente d) {
        try (Connection con = new Conexion().conectar()) {
            int id = this.idPorCodigo(con, "docente", d.getCodigo());
            if (id < 0 || !this.documentoLibre(con, d.getNro_doc(), id)) {
                return false;
            }
            con.setAutoCommit(false);
            try {
                this.actualizarPersona(con, d, id);
                PreparedStatement sql = con.prepareStatement("UPDATE docente SET especialidad = ?, "
                        + "tarifa_hora = ?, bonificacion = ?, horas_dictadas = ? WHERE persona_id = ?");
                sql.setString(1, d.getEspecialidad());
                sql.setDouble(2, d.getTarifa_hora());
                sql.setDouble(3, d.getBonificacion());
                sql.setInt(4, d.getHoras_dictadas());
                sql.setInt(5, id);
                sql.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            System.out.println("Error de base de datos al modificar el docente: " + ex.getMessage());
            return false;
        }
    }

    // Id de la persona que tiene ese codigo en la tabla estudiante o docente; -1 si no existe
    private int idPorCodigo(Connection con, String tabla, String codigo) throws SQLException {
        PreparedStatement sql = con.prepareStatement("SELECT persona_id FROM " + tabla + " WHERE codigo = ?");
        sql.setString(1, codigo);
        ResultSet res = sql.executeQuery();
        if (res.next()) {
            return res.getInt(1);
        }
        System.out.println("Error: no existe el " + tabla + " con código " + codigo);
        return -1;
    }

    // Al modificar, el documento nuevo no puede pertenecer a otra persona
    private boolean documentoLibre(Connection con, String nro_doc, int id) throws SQLException {
        PreparedStatement sql = con.prepareStatement("SELECT COUNT(*) FROM persona WHERE nro_doc = ? AND id <> ?");
        sql.setString(1, nro_doc);
        sql.setInt(2, id);
        ResultSet res = sql.executeQuery();
        res.next();
        if (res.getInt(1) > 0) {
            System.out.println("Error: el documento " + nro_doc + " ya pertenece a otra persona");
            return false;
        }
        return true;
    }

    private void actualizarPersona(Connection con, Persona p, int id) throws SQLException {
        PreparedStatement sql = con.prepareStatement("UPDATE persona SET tipo_doc = ?, nro_doc = ?, "
                + "nombres = ?, ape_paterno = ?, ape_materno = ?, telefono = ? WHERE id = ?");
        sql.setString(1, p.getTipo_doc());
        sql.setString(2, p.getNro_doc());
        sql.setString(3, p.getNombres());
        sql.setString(4, p.getApe_paterno());
        sql.setString(5, p.getApe_materno());
        sql.setString(6, p.getTelefono());
        sql.setInt(7, id);
        sql.executeUpdate();
    }

    // Actualiza la fecha de ultima visita del estudiante a la fecha de hoy
    public boolean registrarVisita(String codigo) {
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("UPDATE estudiante SET fec_ultima_visita = ? WHERE codigo = ?");
            sql.setDate(1, Date.valueOf(LocalDate.now()));
            sql.setString(2, codigo);
            return sql.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
            return false;
        }
    }

    // ======================= ELIMINAR =======================

    /**
     * Elimina un estudiante solo si no tiene matriculas ni asistencias (la
     * base de datos tambien lo impide con sus llaves foraneas). Se borra la
     * fila de persona y la de estudiante se borra sola (ON DELETE CASCADE).
     * Si su apoderado ya no tiene otros estudiantes a cargo, tambien se borra.
     */
    public boolean eliminarEstudiante(String codigo) {
        try (Connection con = new Conexion().conectar()) {
            int id = this.idPorCodigo(con, "estudiante", codigo);
            if (id < 0) {
                return false;
            }
            int matriculas = this.contar(con, "SELECT COUNT(*) FROM matricula WHERE estudiante_id = ?", id);
            if (matriculas > 0) {
                System.out.println("Error: no se puede eliminar a " + codigo + " porque tiene "
                        + matriculas + " matrícula(s); primero anúlelas en Pagos y anulaciones");
                return false;
            }
            int asistencias = this.contar(con, "SELECT COUNT(*) FROM asistencia WHERE estudiante_id = ?", id);
            if (asistencias > 0) {
                System.out.println("Error: no se puede eliminar a " + codigo + " porque tiene "
                        + asistencias + " asistencia(s) registrada(s)");
                return false;
            }
            con.setAutoCommit(false);
            try {
                PreparedStatement sql = con.prepareStatement("DELETE FROM persona WHERE id = ?");
                sql.setInt(1, id);
                boolean borrado = sql.executeUpdate() > 0;
                this.borrarApoderadosSinEstudiantes(con);
                con.commit();
                return borrado;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al eliminar el estudiante: " + e.getMessage());
            return false;
        }
    }

    // Elimina un docente solo si no es tutor de ninguna matricula
    public boolean eliminarDocente(String codigo) {
        try (Connection con = new Conexion().conectar()) {
            int id = this.idPorCodigo(con, "docente", codigo);
            if (id < 0) {
                return false;
            }
            int tutorias = this.contar(con, "SELECT COUNT(*) FROM matricula WHERE docente_id = ?", id);
            if (tutorias > 0) {
                System.out.println("Error: no se puede eliminar a " + codigo + " porque es tutor de "
                        + tutorias + " matrícula(s)");
                return false;
            }
            PreparedStatement sql = con.prepareStatement("DELETE FROM persona WHERE id = ?");
            sql.setInt(1, id);
            return sql.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error de base de datos al eliminar el docente: " + e.getMessage());
            return false;
        }
    }

    private int contar(Connection con, String consulta, int id) throws SQLException {
        PreparedStatement sql = con.prepareStatement(consulta);
        sql.setInt(1, id);
        ResultSet res = sql.executeQuery();
        res.next();
        return res.getInt(1);
    }

    // ======================= BUSCAR Y LISTAR =======================

    private Estudiante leerEstudiante(ResultSet res) throws SQLException {
        Estudiante e = new Estudiante();
        e.setTipo_doc(res.getString("tipo_doc"));
        e.setNro_doc(res.getString("nro_doc"));
        e.setNombres(res.getString("nombres"));
        e.setApe_paterno(res.getString("ape_paterno"));
        e.setApe_materno(res.getString("ape_materno"));
        e.setTelefono(res.getString("telefono"));
        e.setCodigo(res.getString("codigo"));
        e.cargarFec_nacimiento(res.getDate("fec_nacimiento").toLocalDate());
        e.setColegio(res.getString("colegio"));
        e.setCarrera_objetivo(res.getString("carrera_objetivo"));
        if (res.getString("a_nro_doc") != null) { // LEFT JOIN: null si no tiene apoderado
            Apoderado a = new Apoderado(res.getString("a_tipo_doc"), res.getString("a_nro_doc"),
                    res.getString("a_nombres"), res.getString("a_ape_paterno"), res.getString("a_ape_materno"),
                    res.getString("a_telefono"), res.getString("a_parentesco"), res.getString("a_correo"));
            e.setApoderado(a);
        }
        e.setFec_ultima_visita(res.getDate("fec_ultima_visita").toLocalDate());
        return e;
    }

    private Apoderado leerApoderado(ResultSet res) throws SQLException {
        return new Apoderado(res.getString("tipo_doc"), res.getString("nro_doc"), res.getString("nombres"),
                res.getString("ape_paterno"), res.getString("ape_materno"), res.getString("telefono"),
                res.getString("parentesco"), res.getString("correo"));
    }

    private Docente leerDocente(ResultSet res) throws SQLException {
        Docente d = new Docente();
        d.setTipo_doc(res.getString("tipo_doc"));
        d.setNro_doc(res.getString("nro_doc"));
        d.setNombres(res.getString("nombres"));
        d.setApe_paterno(res.getString("ape_paterno"));
        d.setApe_materno(res.getString("ape_materno"));
        d.setTelefono(res.getString("telefono"));
        d.setCodigo(res.getString("codigo"));
        d.setEspecialidad(res.getString("especialidad"));
        d.setTarifa_hora(res.getDouble("tarifa_hora"));
        d.setBonificacion(res.getDouble("bonificacion"));
        d.setHoras_dictadas(res.getInt("horas_dictadas"));
        d.cargarTutorias(res.getInt("tutorias"), res.getDouble("monto"));
        return d;
    }

    // Ejecuta una consulta de estudiantes y les carga su historial de ciclos
    private ArrayList<Estudiante> consultarEstudiantes(String condicion, Object... valores) {
        ArrayList<Estudiante> lista = new ArrayList();
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement(SELECT_ESTUDIANTE + condicion);
            for (int i = 0; i < valores.length; i++) {
                sql.setObject(i + 1, valores[i]);
            }
            ResultSet res = sql.executeQuery();
            while (res.next()) {
                lista.add(this.leerEstudiante(res));
            }
            this.cargarHistoriales(con, lista);
        } catch (SQLException e) {
            System.out.println("Error de base de datos al listar los estudiantes: " + e.getMessage());
        }
        return lista;
    }

    /**
     * AGREGACION: llena la lista de ciclos de cada estudiante. Un solo
     * SELECT con JOIN de matricula, estudiante y ciclo trae todo el historial.
     */
    private void cargarHistoriales(Connection con, ArrayList<Estudiante> estudiantes) throws SQLException {
        if (estudiantes.isEmpty()) {
            return;
        }
        PreparedStatement sql = con.prepareStatement("SELECT e.codigo AS e_codigo, "
                + CicloController.COLUMNAS_CICLO + CicloController.FROM_CICLO
                + "INNER JOIN matricula m ON m.ciclo_id = c.id "
                + "INNER JOIN estudiante e ON e.persona_id = m.estudiante_id "
                + "ORDER BY m.fecha, m.id");
        ResultSet res = sql.executeQuery();
        while (res.next()) {
            String codigo = res.getString("e_codigo");
            for (Estudiante e : estudiantes) {
                if (e.getCodigo().equals(codigo)) {
                    e.agregarMatricula(CicloController.leerCiclo(res));
                }
            }
        }
    }

    private ArrayList<Docente> consultarDocentes(String condicion, Object... valores) {
        ArrayList<Docente> lista = new ArrayList();
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement(SELECT_DOCENTE + condicion);
            for (int i = 0; i < valores.length; i++) {
                sql.setObject(i + 1, valores[i]);
            }
            ResultSet res = sql.executeQuery();
            while (res.next()) {
                lista.add(this.leerDocente(res));
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al listar los docentes: " + e.getMessage());
        }
        return lista;
    }

    // Todos los estudiantes ordenados por apellido
    public ArrayList<Estudiante> listarEstudiantes() {
        return this.consultarEstudiantes("ORDER BY p.ape_paterno, p.ape_materno, p.nombres");
    }

    /**
     * Sobrecarga: busca por parte del codigo, documento, nombres o apellidos
     * (consulta con filtro LIKE).
     */
    public ArrayList<Estudiante> listarEstudiantes(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return this.listarEstudiantes();
        }
        String patron = "%" + texto.trim() + "%";
        return this.consultarEstudiantes("WHERE e.codigo LIKE ? OR p.nro_doc LIKE ? OR p.nombres LIKE ? "
                + "OR p.ape_paterno LIKE ? OR p.ape_materno LIKE ? "
                + "ORDER BY p.ape_paterno, p.ape_materno, p.nombres", patron, patron, patron, patron, patron);
    }

    public ArrayList<Docente> listarDocentes() {
        return this.consultarDocentes("ORDER BY p.ape_paterno, p.ape_materno, p.nombres");
    }

    // Sobrecarga: solo los docentes de una especialidad
    public ArrayList<Docente> listarDocentes(String especialidad) {
        if (especialidad == null || especialidad.equalsIgnoreCase("TODAS")) {
            return this.listarDocentes();
        }
        return this.consultarDocentes("WHERE d.especialidad = ? ORDER BY p.ape_paterno, p.ape_materno",
                especialidad.toUpperCase());
    }

    public Estudiante buscarEstudiante(String codigo) {
        if (codigo == null) {
            return null;
        }
        ArrayList<Estudiante> lista = this.consultarEstudiantes("WHERE e.codigo = ?", codigo.trim().toUpperCase());
        return lista.isEmpty() ? null : lista.get(0);
    }

    // Apoderado con ese numero de documento (null si no esta registrado como apoderado)
    public Apoderado buscarApoderado(String nro_doc) {
        if (nro_doc == null || nro_doc.trim().isEmpty()) {
            return null;
        }
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement(SELECT_APODERADO + "WHERE p.nro_doc = ?");
            sql.setString(1, nro_doc.trim());
            ResultSet res = sql.executeQuery();
            if (res.next()) {
                return this.leerApoderado(res);
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al buscar el apoderado: " + e.getMessage());
        }
        return null;
    }

    // Todos los apoderados registrados, ordenados por apellido
    public ArrayList<Apoderado> listarApoderados() {
        ArrayList<Apoderado> lista = new ArrayList();
        try (Connection con = new Conexion().conectar()) {
            ResultSet res = con.prepareStatement(SELECT_APODERADO
                    + "ORDER BY p.ape_paterno, p.ape_materno, p.nombres").executeQuery();
            while (res.next()) {
                lista.add(this.leerApoderado(res));
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al listar los apoderados: " + e.getMessage());
        }
        return lista;
    }

    // Estudiantes que tiene a su cargo el apoderado con ese documento
    public ArrayList<Estudiante> listarEstudiantesDeApoderado(String nro_doc) {
        return this.consultarEstudiantes("WHERE pa.nro_doc = ? ORDER BY e.codigo", nro_doc);
    }

    public Docente buscarDocente(String codigo) {
        if (codigo == null) {
            return null;
        }
        ArrayList<Docente> lista = this.consultarDocentes("WHERE d.codigo = ?", codigo.trim().toUpperCase());
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Busca por numero de documento y devuelve un Estudiante, un Docente o un
     * Apoderado segun lo que sea la persona (el resultado se trata como
     * Persona: upcasting). Devuelve null si el documento no esta registrado.
     */
    public Persona buscarPorDocumento(String nro_doc) {
        if (nro_doc == null || nro_doc.trim().isEmpty()) {
            return null;
        }
        ArrayList<Estudiante> estudiantes = this.consultarEstudiantes("WHERE p.nro_doc = ?", nro_doc.trim());
        if (!estudiantes.isEmpty()) {
            return estudiantes.get(0);
        }
        ArrayList<Docente> docentes = this.consultarDocentes("WHERE p.nro_doc = ?", nro_doc.trim());
        if (!docentes.isEmpty()) {
            return docentes.get(0);
        }
        return this.buscarApoderado(nro_doc);
    }

    // true si el codigo ya lo usa un estudiante o un docente
    public boolean existeCodigo(String codigo) {
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("SELECT (SELECT COUNT(*) FROM estudiante WHERE codigo = ?) "
                    + "+ (SELECT COUNT(*) FROM docente WHERE codigo = ?)");
            sql.setString(1, codigo.trim().toUpperCase());
            sql.setString(2, codigo.trim().toUpperCase());
            ResultSet res = sql.executeQuery();
            res.next();
            return res.getInt(1) > 0;
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
            return false;
        }
    }

    public int contarEstudiantes() {
        return this.contarFilas("SELECT COUNT(*) FROM estudiante");
    }

    public int contarDocentes() {
        return this.contarFilas("SELECT COUNT(*) FROM docente");
    }

    public int contarApoderados() {
        return this.contarFilas("SELECT COUNT(*) FROM apoderado");
    }

    private int contarFilas(String consulta) {
        try (Connection con = new Conexion().conectar()) {
            ResultSet res = con.prepareStatement(consulta).executeQuery();
            res.next();
            return res.getInt(1);
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
            return 0;
        }
    }

    // Planilla docente: suma del pago total (horas + bonificacion) de todos los docentes
    public double calcularPlanillaDocente() {
        double total = 0;
        for (Docente d : this.listarDocentes()) {
            total = total + d.calcularPagoTotal();
        }
        return Math.round(total * 100) / 100.0;
    }
}
