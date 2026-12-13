package cl.duoc.dentagest.dentagest.dao;

import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Paciente;
import cl.duoc.dentagest.dentagest.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO implements IPacienteDAO {

    @Override
    public void insertar(Paciente paciente) throws PersistenciaException {
        String sql = "INSERT INTO paciente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet claves = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, paciente.getRut());
            ps.setString(2, paciente.getNombreCompleto());
            ps.setString(3, paciente.getTelefono());
            ps.setString(4, paciente.getCorreo());
            ps.executeUpdate();

            claves = ps.getGeneratedKeys();
            if (claves.next()) {
                paciente.setIdPaciente(claves.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el paciente con RUT " + paciente.getRut()
                    + ": " + e.getMessage(), e);
        } finally {
            cerrarRecursos(claves, ps, conn);
        }
    }

    @Override
    public List<Paciente> listarTodos() throws PersistenciaException {
        String sql = "SELECT id_paciente, rut, nombre_completo, telefono, correo "
                + "FROM paciente ORDER BY nombre_completo";
        List<Paciente> lista = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(armarPaciente(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pacientes: " + e.getMessage(), e);
        } finally {
            cerrarRecursos(rs, ps, conn);
        }
        return lista;
    }

    @Override
    public Paciente buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT id_paciente, rut, nombre_completo, telefono, correo "
                + "FROM paciente WHERE rut = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Paciente paciente = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, rut);
            rs = ps.executeQuery();
            if (rs.next()) {
                paciente = armarPaciente(rs);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el paciente con RUT " + rut
                    + ": " + e.getMessage(), e);
        } finally {
            cerrarRecursos(rs, ps, conn);
        }
        return paciente;
    }

    @Override
    public void actualizar(Paciente paciente) throws PersistenciaException {
        String sql = "UPDATE paciente SET nombre_completo = ?, telefono = ?, correo = ? WHERE id_paciente = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, paciente.getNombreCompleto());
            ps.setString(2, paciente.getTelefono());
            ps.setString(3, paciente.getCorreo());
            ps.setInt(4, paciente.getIdPaciente());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el paciente con id "
                    + paciente.getIdPaciente() + ": " + e.getMessage(), e);
        } finally {
            cerrarRecursos(null, ps, conn);
        }
    }

    @Override
    public boolean eliminar(int idPaciente) throws PersistenciaException {
        String sql = "DELETE FROM paciente WHERE id_paciente = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPaciente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el paciente con id " + idPaciente
                    + " (verifique si tiene tratamientos asociados): " + e.getMessage(), e);
        } finally {
            cerrarRecursos(null, ps, conn);
        }
    }

    private Paciente armarPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        p.setIdPaciente(rs.getInt("id_paciente"));
        p.setRut(rs.getString("rut"));
        p.setNombreCompleto(rs.getString("nombre_completo"));
        p.setTelefono(rs.getString("telefono"));
        p.setCorreo(rs.getString("correo"));
        return p;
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