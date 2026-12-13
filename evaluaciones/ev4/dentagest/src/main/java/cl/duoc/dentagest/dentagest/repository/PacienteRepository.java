package cl.duoc.dentagest.dentagest.repository;

import cl.duoc.dentagest.dentagest.dao.IPacienteDAO;
import cl.duoc.dentagest.dentagest.exception.DatoInvalidoException;
import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Paciente;
import cl.duoc.dentagest.dentagest.util.Validador;

import java.util.ArrayList;
import java.util.List;

public class PacienteRepository {

    private final IPacienteDAO pacienteDAO;
    private final List<Paciente> pacientes = new ArrayList<>();

    public PacienteRepository(IPacienteDAO pacienteDAO) {
        this.pacienteDAO = pacienteDAO;
    }

    public List<Paciente> obtenerTodos() throws PersistenciaException {
        List<Paciente> desdeBD = pacienteDAO.listarTodos();
        pacientes.clear();
        pacientes.addAll(desdeBD);
        return new ArrayList<>(pacientes);
    }

    public void guardar(Paciente paciente) throws PersistenciaException, DatoInvalidoException {
        validar(paciente);

        if (pacienteDAO.buscarPorRut(paciente.getRut()) != null) {
            throw new DatoInvalidoException("Ya existe un paciente registrado con el RUT " + paciente.getRut() + ".");
        }

        pacienteDAO.insertar(paciente);
        pacientes.add(paciente);
    }

    public void actualizar(Paciente paciente) throws PersistenciaException, DatoInvalidoException {
        validar(paciente);

        pacienteDAO.actualizar(paciente);

        for (int i = 0; i < pacientes.size(); i++) {
            if (pacientes.get(i).getIdPaciente() == paciente.getIdPaciente()) {
                pacientes.set(i, paciente);
                break;
            }
        }
    }

    public boolean eliminar(int idPaciente) throws PersistenciaException {
        boolean eliminado = pacienteDAO.eliminar(idPaciente);
        if (eliminado) {
            pacientes.removeIf(p -> p.getIdPaciente() == idPaciente);
        }
        return eliminado;
    }

    public Paciente buscarPorRut(String rut) throws PersistenciaException {
        return pacienteDAO.buscarPorRut(rut);
    }

    private void validar(Paciente paciente) throws DatoInvalidoException {
        if (paciente == null) {
            throw new DatoInvalidoException("El paciente no puede ser nulo.");
        }
        Validador.validarRut(paciente.getRut());
        Validador.validarTextoObligatorio(paciente.getNombreCompleto(), "Nombre Completo");
    }
}