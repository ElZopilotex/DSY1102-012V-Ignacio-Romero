package cl.duoc.dentagest.dentagest.dao;

import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Paciente;

import java.util.List;

public interface IPacienteDAO {
    void insertar(Paciente paciente) throws PersistenciaException;
    List<Paciente> listarTodos() throws PersistenciaException;
    Paciente buscarPorRut(String rut) throws PersistenciaException;
    void actualizar(Paciente paciente) throws PersistenciaException;
    boolean eliminar(int idPaciente) throws PersistenciaException;
}