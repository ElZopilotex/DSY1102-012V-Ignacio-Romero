package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.model.Vivienda;

import java.util.List;

/**
 * Contrato de acceso a datos de las viviendas de la administradora.
 * <p>
 * Define qué operaciones de almacenamiento necesita la aplicación, sin indicar
 * dónde ni cómo se guarda la información. Cada forma de almacenamiento
 * corresponde a una clase que implementa esta interfaz.
 * <p>
 * Si una operación no puede completarse, la implementación debe lanzar una
 * {@link PersistenciaException} con un mensaje que explique el problema.
 * <p>
 * Esta interfaz no debe modificarse.
 */
public interface ViviendaDAO {

    /**
     * Obtiene todas las viviendas almacenadas. Cada vivienda se entrega como
     * objeto de su tipo real (Departamento o Casa), con todos sus datos y su
     * identificador.
     *
     * @return lista de viviendas; vacía si no hay registros
     * @throws PersistenciaException si no es posible leer la información
     */
    List<Vivienda> obtenerTodos();

    /**
     * Almacena una vivienda nueva con todos sus datos. El identificador de la
     * vivienda lo genera el almacenamiento.
     *
     * @param vivienda vivienda a almacenar
     * @throws PersistenciaException si no es posible almacenar la vivienda
     */
    void insertar(Vivienda vivienda);

    /**
     * Reemplaza los datos almacenados de la vivienda cuyo identificador
     * coincide con el de la vivienda recibida.
     *
     * @param vivienda vivienda con los datos actualizados
     * @throws PersistenciaException si no es posible actualizar la vivienda
     */
    void actualizar(Vivienda vivienda);

    /**
     * Elimina la vivienda que tiene el identificador indicado.
     *
     * @param id identificador de la vivienda a eliminar
     * @throws PersistenciaException si no es posible eliminar la vivienda
     */
    void eliminar(int id);
}
