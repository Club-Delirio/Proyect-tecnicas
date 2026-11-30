package academia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Controlador del registro de asistencia: registrar, eliminar, listar y
 * calcular el porcentaje de asistencia de cada estudiante en la base de datos.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class AsistenciaController {
    private PersonaController personas = new PersonaController();
    private CicloController ciclos = new CicloController();

    // Cuenta como asistencia todo lo que no sea AUSENTE (igual que Asistencia.cuentaComoAsistio)
    private static final String ASISTIO = "SUM(CASE WHEN a.estado <> 'AUSENTE' THEN 1 ELSE 0 END)";

    /**
     * Registra una asistencia. El estudiante debe estar matriculado en el
     * ciclo y no puede tener ya un registro en la misma fecha.
     */
    public boolean agregarAsistencia(Asistencia nueva) {
        if (nueva == null || nueva.getEstudiante() == null || nueva.getCiclo() == null
                || nueva.getFecha() == null || nueva.getEstado() == null) {
            System.out.println("Error: la asistencia está incompleta");
            return false;
        }
        String estudiante = nueva.getEstudiante().getCodigo();
        String ciclo = nueva.getCiclo().getCodigo();
        if (!new MatriculaController().existeMatricula(estudiante, ciclo)) {
            System.out.println("Error: " + estudiante + " no está matriculado en " + ciclo);
            return false;
        }
        if (this.existeRegistro(estudiante, ciclo, nueva.getFecha())) {
            System.out.println("Error: ya se registró la asistencia de " + estudiante + " en "
                    + ciclo + " el " + nueva.getFecha());
            return false;
        }
        try (Connection con = new Conexion().conectar()) {
            String codigo = this.generarCodigo(con);
            PreparedStatement sql = con.prepareStatement("INSERT INTO asistencia (codigo, estudiante_id, "
                    + "ciclo_id, fecha, estado, observacion) VALUES (?, "
                    + "(SELECT persona_id FROM estudiante WHERE codigo = ?), "
                    + "(SELECT id FROM ciclo WHERE codigo = ?), ?, ?, ?)");
            sql.setString(1, codigo);
            sql.setString(2, estudiante);
            sql.setString(3, ciclo);
            sql.setDate(4, Date.valueOf(nueva.getFecha()));
            sql.setString(5, nueva.getEstado());
            sql.setString(6, nueva.getObservacion());
            sql.executeUpdate();
            nueva.setCodigo(codigo);
            return true;
        } catch (SQLException e) {
            System.out.println("Error de base de datos al registrar la asistencia: " + e.getMessage());
            return false;
        }
    }

    // Siguiente codigo correlativo ASI-0001, ASI-0002, ...
    private String generarCodigo(Connection con) throws SQLException {
        ResultSet res = con.prepareStatement("SELECT codigo FROM asistencia").executeQuery();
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
        return String.format("ASI-%04d", mayor + 1);
    }

    // Elimina un registro de asistencia mal ingresado
    public boolean eliminarAsistencia(String codigo) {
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("DELETE FROM asistencia WHERE codigo = ?");
            sql.setString(1, codigo);
            if (sql.executeUpdate() == 0) {
                System.out.println("Error: no existe la asistencia " + codigo);
                return false;
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Error de base de datos al eliminar la asistencia: " + e.getMessage());
            return false;
        }
    }

    // true si el estudiante ya tiene asistencia en ese ciclo y esa fecha
    public boolean existeRegistro(String codigo_estudiante, String codigo_ciclo, LocalDate fecha) {
        return this.entero("SELECT COUNT(*) FROM asistencia a "
                + "INNER JOIN estudiante e ON e.persona_id = a.estudiante_id "
                + "INNER JOIN ciclo c ON c.id = a.ciclo_id "
                + "WHERE e.codigo = ? AND c.codigo = ? AND a.fecha = ?",
                codigo_estudiante, codigo_ciclo, Date.valueOf(fecha)) > 0;
    }

    /**
     * Lista los registros de un ciclo, del mas reciente al mas antiguo
     * (JOIN de asistencia con estudiante y ciclo).
     */
    public ArrayList<Asistencia> listarAsistencias(String codigo_ciclo) {
        ArrayList<Asistencia> lista = new ArrayList();
        Ciclo ciclo = this.ciclos.buscarCiclo(codigo_ciclo);
        if (ciclo == null) {
            return lista;
        }
        HashMap<String, Estudiante> estudiantes = new HashMap();
        for (Estudiante e : this.personas.listarEstudiantes()) {
            estudiantes.put(e.getCodigo(), e);
        }
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("SELECT a.codigo, a.fecha, a.estado, a.observacion, "
                    + "e.codigo AS cod_estudiante FROM asistencia a "
                    + "INNER JOIN estudiante e ON e.persona_id = a.estudiante_id "
                    + "INNER JOIN ciclo c ON c.id = a.ciclo_id "
                    + "WHERE c.codigo = ? ORDER BY a.fecha DESC, a.codigo DESC");
            sql.setString(1, ciclo.getCodigo());
            ResultSet res = sql.executeQuery();
            while (res.next()) {
                Asistencia a = new Asistencia(estudiantes.get(res.getString("cod_estudiante")), ciclo,
                        res.getDate("fecha").toLocalDate());
                a.setCodigo(res.getString("codigo"));
                a.setEstado(res.getString("estado"));
                a.setObservacion(res.getString("observacion"));
                lista.add(a);
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos al listar las asistencias: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Reporte por matricula: cuantas sesiones tiene cada estudiante en cada
     * ciclo y a cuantas asistio (JOIN de tres tablas y GROUP BY). Cada fila
     * tiene: codigo del estudiante, nombre, codigo del ciclo, asistio, sesiones.
     */
    public ArrayList<Object[]> reportePorMatricula() {
        ArrayList<Object[]> filas = new ArrayList();
        try (Connection con = new Conexion().conectar()) {
            ResultSet res = con.prepareStatement("SELECT e.codigo AS cod_estudiante, p.ape_paterno, "
                    + "p.ape_materno, p.nombres, c.codigo AS cod_ciclo, "
                    + ASISTIO + " AS asistio, COUNT(*) AS sesiones "
                    + "FROM asistencia a "
                    + "INNER JOIN estudiante e ON e.persona_id = a.estudiante_id "
                    + "INNER JOIN persona p ON p.id = e.persona_id "
                    + "INNER JOIN ciclo c ON c.id = a.ciclo_id "
                    + "GROUP BY e.codigo, p.ape_paterno, p.ape_materno, p.nombres, c.codigo "
                    + "ORDER BY p.ape_paterno, p.ape_materno, c.codigo").executeQuery();
            while (res.next()) {
                filas.add(new Object[]{res.getString("cod_estudiante"),
                    res.getString("ape_paterno") + " " + res.getString("ape_materno") + ", " + res.getString("nombres"),
                    res.getString("cod_ciclo"), res.getInt("asistio"), res.getInt("sesiones")});
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos en el reporte de asistencia: " + e.getMessage());
        }
        return filas;
    }

    // Porcentaje de asistencia de un estudiante en un ciclo; -1 si no tiene sesiones
    public int calcularPorcentaje(String codigo_estudiante, String codigo_ciclo) {
        return this.porcentaje("WHERE e.codigo = ? AND c.codigo = ?", codigo_estudiante, codigo_ciclo);
    }

    // Sobrecarga: porcentaje del estudiante en todos sus ciclos
    public int calcularPorcentaje(String codigo_estudiante) {
        return this.porcentaje("WHERE e.codigo = ?", codigo_estudiante);
    }

    private int porcentaje(String condicion, Object... valores) {
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement("SELECT " + ASISTIO + " AS asistio, COUNT(*) AS sesiones "
                    + "FROM asistencia a INNER JOIN estudiante e ON e.persona_id = a.estudiante_id "
                    + "INNER JOIN ciclo c ON c.id = a.ciclo_id " + condicion);
            for (int i = 0; i < valores.length; i++) {
                sql.setObject(i + 1, valores[i]);
            }
            ResultSet res = sql.executeQuery();
            res.next();
            int sesiones = res.getInt("sesiones");
            if (sesiones == 0) {
                return -1;
            }
            return (int) Math.round(res.getInt("asistio") * 100.0 / sesiones);
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
            return -1;
        }
    }

    // Estudiantes con menos de 70% de asistencia en el total de sus ciclos
    public int contarEnRiesgo() {
        int riesgo = 0;
        try (Connection con = new Conexion().conectar()) {
            ResultSet res = con.prepareStatement("SELECT " + ASISTIO + " AS asistio, COUNT(*) AS sesiones "
                    + "FROM asistencia a GROUP BY a.estudiante_id").executeQuery();
            while (res.next()) {
                if (res.getInt("asistio") * 100.0 / res.getInt("sesiones") < 70) {
                    riesgo = riesgo + 1;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
        }
        return riesgo;
    }

    public int contarPorEstado(String estado) {
        return this.entero("SELECT COUNT(*) FROM asistencia WHERE estado = ?", estado);
    }

    public int getCantidad() {
        return this.entero("SELECT COUNT(*) FROM asistencia");
    }

    private int entero(String consulta, Object... valores) {
        try (Connection con = new Conexion().conectar()) {
            PreparedStatement sql = con.prepareStatement(consulta);
            for (int i = 0; i < valores.length; i++) {
                sql.setObject(i + 1, valores[i]);
            }
            ResultSet res = sql.executeQuery();
            res.next();
            return res.getInt(1);
        } catch (SQLException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
            return 0;
        }
    }
}
