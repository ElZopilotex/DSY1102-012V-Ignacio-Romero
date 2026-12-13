package cl.duoc.dentagest.dentagest.repository;

import cl.duoc.dentagest.dentagest.dao.ITratamientoDAO;
import cl.duoc.dentagest.dentagest.exception.DatoInvalidoException;
import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Ortodoncia;
import cl.duoc.dentagest.dentagest.model.Tratamiento;
import cl.duoc.dentagest.dentagest.util.Validador;

import java.util.ArrayList;
import java.util.List;

public class TratamientoRepository {

    private final ITratamientoDAO tratamientoDAO;
    private final List<Tratamiento> tratamientos = new ArrayList<>();

    public TratamientoRepository(ITratamientoDAO tratamientoDAO) {
        this.tratamientoDAO = tratamientoDAO;
    }

    public List<Tratamiento> obtenerTodos() throws PersistenciaException {
        List<Tratamiento> desdeBD = tratamientoDAO.listarTodos();
        tratamientos.clear();
        tratamientos.addAll(desdeBD);
        return new ArrayList<>(tratamientos);
    }

    public void guardar(Tratamiento tratamiento) throws PersistenciaException, DatoInvalidoException {
        validar(tratamiento);

        obtenerTodos();
        for (Tratamiento existente : tratamientos) {
            if (existente.getCodigo().equalsIgnoreCase(tratamiento.getCodigo())) {
                throw new DatoInvalidoException("Ya existe un tratamiento con el código " + tratamiento.getCodigo() + ".");
            }
        }

        tratamientoDAO.insertar(tratamiento);
        tratamientos.add(tratamiento);
    }

    public void actualizar(Tratamiento tratamiento) throws PersistenciaException, DatoInvalidoException {
        validar(tratamiento);

        tratamientoDAO.actualizar(tratamiento);

        for (int i = 0; i < tratamientos.size(); i++) {
            if (tratamientos.get(i).getIdTratamiento() == tratamiento.getIdTratamiento()) {
                tratamientos.set(i, tratamiento);
                break;
            }
        }
    }

    public boolean eliminar(int idTratamiento) throws PersistenciaException {
        boolean eliminado = tratamientoDAO.eliminar(idTratamiento);
        if (eliminado) {
            tratamientos.removeIf(t -> t.getIdTratamiento() == idTratamiento);
        }
        return eliminado;
    }

    public double calcularTotalFacturado() {
        double total = 0;
        for (Tratamiento t : tratamientos) {
            total = total + t.calcularCostoFinal();
        }
        return total;
    }

    private void validar(Tratamiento tratamiento) throws DatoInvalidoException {
        if (tratamiento == null) {
            throw new DatoInvalidoException("El tratamiento no puede ser nulo.");
        }
        Validador.validarCodigoTratamiento(tratamiento.getCodigo());
        if (tratamiento.getPaciente() == null) {
            throw new DatoInvalidoException("Debe seleccionar un paciente.");
        }
        Validador.validarPiezaDental(tratamiento.getPiezaDental());
        Validador.validarCostoBase(tratamiento.getCostoBase());
        if (tratamiento.getFechaRealizacion() == null) {
            throw new DatoInvalidoException("Debe indicar la fecha de realización.");
        }
        Validador.validarTextoObligatorio(tratamiento.getEstado(), "Estado");

        if (tratamiento instanceof Ortodoncia) {
            Validador.validarDuracionMeses(((Ortodoncia) tratamiento).getDuracionMeses());
        }
    }
}