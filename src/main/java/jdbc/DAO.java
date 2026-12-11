package jdbc;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD básicas de acceso a datos con JDBC.
 *
 * @param <T> tipo de la entidad gestionada
 */
public interface DAO <T> {

    /**
     * Busca una entidad por su identificador.
     *
     * @param id identificador de la entidad
     * @return la entidad, o {@link Optional#empty()} si no existe
     */
    Optional<T> findById(int id);

    /**
     * Devuelve todas las entidades.
     *
     * @return lista de entidades (vacía si no hay ninguna)
     */
    List<T> findAll();

    /**
     * Inserta una entidad nueva y le asigna el id generado por la base de datos.
     *
     * @param obj entidad a insertar
     * @return la misma entidad, con su id ya asignado
     */
    T save(T obj);

    /**
     * Actualiza una entidad existente.
     *
     * @param obj entidad con los datos nuevos; debe tener id
     * @throws RuntimeException si no se actualiza ningún registro
     */
    void update(T obj);

    /**
     * Elimina una entidad por su identificador.
     *
     * @param id identificador de la entidad
     * @throws RuntimeException si no se elimina ningún registro
     */
    void deleteById(int id);

}
