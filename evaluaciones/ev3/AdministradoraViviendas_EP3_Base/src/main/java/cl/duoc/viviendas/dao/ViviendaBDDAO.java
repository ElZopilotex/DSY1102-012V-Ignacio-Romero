package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Vivienda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ViviendaBDDAO implements ViviendaDAO {

    private static final int TIPO_DEPARTAMENTO = 1;
    private static final int TIPO_CASA = 2;

    @Override
    public List<Vivienda> obtenerTodos() {
        String sql = """
                SELECT v.id, v.id_tipo, v.codigo, v.superficie, v.habitaciones,
                       d.piso, d.gasto_comun_al_dia, d.estacionamiento_asignado,
                       c.tiene_patio
                FROM viviendas v
                LEFT JOIN departamentos d ON v.id = d.id_vivienda
                LEFT JOIN casas c ON v.id = c.id_vivienda
                ORDER BY v.id
                """;

        List<Vivienda> lista = new ArrayList<>();
        Connection conn = null;

        try {
            conn = Conexion.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("id");
                    int idTipo = rs.getInt("id_tipo");
                    String codigo = rs.getString("codigo");
                    double superficie = rs.getDouble("superficie");
                    int habitaciones = rs.getInt("habitaciones");

                    if (idTipo == TIPO_DEPARTAMENTO) {
                        int piso = rs.getInt("piso");
                        boolean gastoComunAlDia = rs.getBoolean("gasto_comun_al_dia");
                        boolean estacionamiento = rs.getBoolean("estacionamiento_asignado");

                        Departamento depto = new Departamento(codigo, superficie, habitaciones, piso, gastoComunAlDia);
                        depto.setId(id);
                        if (estacionamiento) {
                            depto.asignarEstacionamiento();
                        }
                        lista.add(depto);
                    } else if (idTipo == TIPO_CASA) {
                        boolean tienePatio = rs.getBoolean("tiene_patio");

                        Casa casa = new Casa(codigo, superficie, habitaciones, tienePatio);
                        casa.setId(id);
                        lista.add(casa);
                    }
                }
            }
            return lista;
        } catch (PersistenciaException e) {
            throw e;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible consultar las viviendas en la base de datos.", e);
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public void insertar(Vivienda vivienda) {
        String sqlVivienda = "INSERT INTO viviendas (id_tipo, codigo, superficie, habitaciones) VALUES (?, ?, ?, ?)";
        String sqlDepto = "INSERT INTO departamentos (id_vivienda, piso, gasto_comun_al_dia, estacionamiento_asignado) VALUES (?, ?, ?, ?)";
        String sqlCasa = "INSERT INTO casas (id_vivienda, tiene_patio) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = Conexion.obtenerConexion();
            conn.setAutoCommit(false);

            int idTipo = (vivienda instanceof Departamento) ? TIPO_DEPARTAMENTO : TIPO_CASA;
            int idGenerado;

            try (PreparedStatement psVivienda = conn.prepareStatement(sqlVivienda, Statement.RETURN_GENERATED_KEYS)) {
                psVivienda.setInt(1, idTipo);
                psVivienda.setString(2, vivienda.getCodigo());
                psVivienda.setDouble(3, vivienda.getSuperficie());
                psVivienda.setInt(4, vivienda.getHabitaciones());
                psVivienda.executeUpdate();

                try (ResultSet keys = psVivienda.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se generó el identificador de la vivienda.");
                    }
                    idGenerado = keys.getInt(1);
                }
            }

            if (vivienda instanceof Departamento depto) {
                try (PreparedStatement psDepto = conn.prepareStatement(sqlDepto)) {
                    psDepto.setInt(1, idGenerado);
                    psDepto.setInt(2, depto.getPiso());
                    psDepto.setBoolean(3, depto.isGastoComunAlDia());
                    psDepto.setBoolean(4, depto.tieneEstacionamientoAsignado());
                    psDepto.executeUpdate();
                }
            } else if (vivienda instanceof Casa casa) {
                try (PreparedStatement psCasa = conn.prepareStatement(sqlCasa)) {
                    psCasa.setInt(1, idGenerado);
                    psCasa.setBoolean(2, casa.isTienePatio());
                    psCasa.executeUpdate();
                }
            }

            conn.commit();
            vivienda.setId(idGenerado);
        } catch (PersistenciaException e) {
            revertirTransaccion(conn);
            throw e;
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("No fue posible registrar la vivienda en la base de datos.", e);
        } finally {
            restaurarAutoCommit(conn);
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Vivienda vivienda) {
        String sqlVivienda = "UPDATE viviendas SET codigo = ?, superficie = ?, habitaciones = ? WHERE id = ?";
        String sqlDepto = "UPDATE departamentos SET piso = ?, gasto_comun_al_dia = ?, estacionamiento_asignado = ? WHERE id_vivienda = ?";
        String sqlCasa = "UPDATE casas SET tiene_patio = ? WHERE id_vivienda = ?";

        Connection conn = null;
        try {
            conn = Conexion.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement psVivienda = conn.prepareStatement(sqlVivienda)) {
                psVivienda.setString(1, vivienda.getCodigo());
                psVivienda.setDouble(2, vivienda.getSuperficie());
                psVivienda.setInt(3, vivienda.getHabitaciones());
                psVivienda.setInt(4, vivienda.getId());
                int filas = psVivienda.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se encontró la vivienda con ID " + vivienda.getId() + " para actualizar.");
                }
            }

            if (vivienda instanceof Departamento depto) {
                try (PreparedStatement psDepto = conn.prepareStatement(sqlDepto)) {
                    psDepto.setInt(1, depto.getPiso());
                    psDepto.setBoolean(2, depto.isGastoComunAlDia());
                    psDepto.setBoolean(3, depto.tieneEstacionamientoAsignado());
                    psDepto.setInt(4, depto.getId());
                    psDepto.executeUpdate();
                }
            } else if (vivienda instanceof Casa casa) {
                try (PreparedStatement psCasa = conn.prepareStatement(sqlCasa)) {
                    psCasa.setBoolean(1, casa.isTienePatio());
                    psCasa.setInt(2, casa.getId());
                    psCasa.executeUpdate();
                }
            }

            conn.commit();
        } catch (PersistenciaException e) {
            revertirTransaccion(conn);
            throw e;
        } catch (SQLException e) {
            revertirTransaccion(conn);
            throw new PersistenciaException("No fue posible actualizar la vivienda en la base de datos.", e);
        } finally {
            restaurarAutoCommit(conn);
            Conexion.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM viviendas WHERE id = ?";

        Connection conn = null;
        try {
            conn = Conexion.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No se encontró la vivienda con ID " + id + " para eliminar.");
                }
            }
        } catch (PersistenciaException e) {
            throw e;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la vivienda de la base de datos.", e);
        } finally {
            Conexion.cerrarConexion(conn);
        }
    }

    private void revertirTransaccion(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restaurarAutoCommit(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }
}