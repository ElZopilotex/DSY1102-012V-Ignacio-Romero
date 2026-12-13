package cl.duoc.dentagest.dentagest.dao;

import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Tratamiento;

import java.util.List;

public interface ITratamientoDAO {
    void insertar(Tratamiento tratamiento) throws PersistenciaException;

    List<Tratamiento> listarTodos() throws PersistenciaException;

    void actualizar(Tratamiento tratamiento) throws PersistenciaException;

    boolean eliminar(int idTratamiento) throws PersistenciaException;
}
