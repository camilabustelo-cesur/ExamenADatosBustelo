package repositories;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones básicas de persistencia con Hibernate.
 * <p>
 * Las implementaciones usan {@code getCurrentSession()}, así que cada llamada debe
 * hacerse dentro de una transacción abierta por quien la invoca.
 *
 * @param <T>  tipo de la entidad
 * @param <ID> tipo del identificador
 */
public interface Repository <T, ID> {

    /**
     * Busca una entidad por su identificador.
     *
     * @param id identificador de la entidad
     * @return la entidad, o {@link Optional#empty()} si no existe
     */
    Optional<T> findById(ID id);

    /**
     * Devuelve todas las entidades.
     *
     * @return lista de entidades (vacía si no hay ninguna)
     */
    List<T> findAll();

    /**
     * Guarda la entidad: la inserta ({@code persist}) si no tiene id,
     * o la fusiona ({@code merge}) si ya lo tiene.
     *
     * @param entity entidad a guardar
     * @return la entidad gestionada por la sesión
     */
    T save(T entity);

    /**
     * Elimina la entidad.
     *
     * @param entity entidad a eliminar
     */
    void delete(T entity);
}