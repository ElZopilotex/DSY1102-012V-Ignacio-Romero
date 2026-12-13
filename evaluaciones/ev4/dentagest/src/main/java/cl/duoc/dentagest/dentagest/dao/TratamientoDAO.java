package cl.duoc.dentagest.dentagest.dao;

import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Limpieza;
import cl.duoc.dentagest.dentagest.model.Ortodoncia;
import cl.duoc.dentagest.dentagest.model.Paciente;
import cl.duoc.dentagest.dentagest.model.Tratamiento;
import cl.duoc.dentagest.dentagest.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TratamientoDAO implements ITratamientoDAO {

    @Override
    public void insertar(Tratamiento tratamiento) throws PersistenciaException {
        String sql = "INSERT INTO tratamiento (codigo, id_paciente, tipo_tratamiento, pieza_dental, fecha, "
                + "estado, costo_base, incluye_fluoracion, duracion_meses) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet claves = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, tratamiento.getCodigo());
            ps.setInt(2, tratamiento.getPaciente().getIdPaciente());
            ps.setString(3, tratamiento.getTipoTratamiento());
            ps.setInt(4, tratamiento.getPiezaDental());
            ps.setDate(5, Date.valueOf(tratamiento.getFechaRealizacion()));
            ps.setString(6, tratamiento.getEstado());
            ps.setDouble(7, tratamiento.getCostoBase());
            asignarDatosEspecificos(ps, tratamiento, 8, 9);
            ps.executeUpdate();

            claves = ps.getGeneratedKeys();
            if (claves.next()) {
                tratamiento.setIdTratamiento(claves.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el tratamiento " + tratamiento.getCodigo()
                    + ": " + e.getMessage(), e);
        } finally {
            cerrarRecursos(claves, ps, conn);
        }
    }

    @Override
    public List<Tratamiento> listarTodos() throws PersistenciaException {
        String sql = "SELECT t.id_tratamiento, t.codigo, t.tipo_tratamiento, t.pieza_dental, t.fecha, "
                + "t.estado, t.costo_base, t.incluye_fluoracion, t.duracion_meses, "
                + "p.id_paciente, p.rut, p.nombre_completo, p.telefono, p.correo "
                + "FROM tratamiento t INNER JOIN paciente p ON t.id_paciente = p.id_paciente "
                + "ORDER BY t.id_tratamiento";
        List<Tratamiento> lista = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(armarTratamiento(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los tratamientos: " + e.getMessage(), e);
        } finally {
            cerrarRecursos(rs, ps, conn);
        }
        return lista;
    }

    @Override
    public void actualizar(Tratamiento tratamiento) throws PersistenciaException {
        String sql = "UPDATE tratamiento SET id_paciente = ?, pieza_dental = ?, fecha = ?, estado = ?, "
                + "costo_base = ?, incluye_fluoracion = ?, duracion_meses = ? WHERE id_tratamiento = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, tratamiento.getPaciente().getIdPaciente());
            ps.setInt(2, tratamiento.getPiezaDental());
            ps.setDate(3, Date.valueOf(tratamiento.getFechaRealizacion()));
            ps.setString(4, tratamiento.getEstado());
            ps.setDouble(5, tratamiento.getCostoBase());
            asignarDatosEspecificos(ps, tratamiento, 6, 7);
            ps.setInt(8, tratamiento.getIdTratamiento());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el tratamiento " + tratamiento.getCodigo()
                    + ": " + e.getMessage(), e);
        } finally {
            cerrarRecursos(null, ps, conn);
        }
    }

    @Override
    public boolean eliminar(int idTratamiento) throws PersistenciaException {
        String sql = "DELETE FROM tratamiento WHERE id_tratamiento = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idTratamiento);
            return ps.executeUpdate() > 0; // true si se borró una fila
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el tratamiento con id " + idTratamiento
                    + ": " + e.getMessage(), e);
        } finally {
            cerrarRecursos(null, ps, conn);
        }
    }

    private void asignarDatosEspecificos(PreparedStatement ps, Tratamiento t, int posFluor, int posMeses)
            throws SQLException {
        if (t instanceof Limpieza) {
            Limpieza limpieza = (Limpieza) t;
            ps.setBoolean(posFluor, limpieza.isIncluyeFluoracion());
            ps.setNull(posMeses, Types.INTEGER);
        } else if (t instanceof Ortodoncia) {
            Ortodoncia ortodoncia = (Ortodoncia) t;
            ps.setNull(posFluor, Types.BOOLEAN);
            ps.setInt(posMeses, ortodoncia.getDuracionMeses());
        } else {
            ps.setNull(posFluor, Types.BOOLEAN);
            ps.setNull(posMeses, Types.INTEGER);
        }
    }

    private Tratamiento armarTratamiento(ResultSet rs) throws SQLException {
        Paciente paciente = new Paciente();
        paciente.setIdPaciente(rs.getInt("id_paciente"));
        paciente.setRut(rs.getString("rut"));
        paciente.setNombreCompleto(rs.getString("nombre_completo"));
        paciente.setTelefono(rs.getString("telefono"));
        paciente.setCorreo(rs.getString("correo"));

        int id = rs.getInt("id_tratamiento");
        String codigo = rs.getString("codigo");
        int pieza = rs.getInt("pieza_dental");
        double costo = rs.getDouble("costo_base");
        java.time.LocalDate fecha = rs.getDate("fecha").toLocalDate();
        String estado = rs.getString("estado");
        String tipo = rs.getString("tipo_tratamiento");

        if ("LIMPIEZA".equals(tipo)) {
            return new Limpieza(id, codigo, paciente, pieza, costo, fecha, estado,
                    rs.getBoolean("incluye_fluoracion"));
        }
        return new Ortodoncia(id, codigo, paciente, pieza, costo, fecha, estado,
                rs.getInt("duracion_meses"));
    }

    private void cerrarRecursos(ResultSet rs, PreparedStatement ps, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar el ResultSet: " + e.getMessage());
            }
        }
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar el PreparedStatement: " + e.getMessage());
            }
        }
        ConexionBD.cerrarConexion(conn);
    }
}