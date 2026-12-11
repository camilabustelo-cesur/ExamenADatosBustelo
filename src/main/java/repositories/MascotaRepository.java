package repositories;

import models.Mascota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio Hibernate de {@link Mascota}.
 * Debe usarse dentro de una transacción abierta.
 */
public class MascotaRepository implements Repository <Mascota, Integer>{

    /** Fábrica de la que se obtiene la sesión actual. */
    private final SessionFactory sessionFactory;

    /**
     * Crea el repositorio.
     *
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public MascotaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Mascota> findById(Integer id) {
        return Optional.ofNullable(sessionFactory
                .getCurrentSession().find(Mascota.class, id));
    }

    /**
     * Devuelve todas las mascotas ordenadas por nombre.
     *
     * @return lista de mascotas (vacía si no hay ninguna)
     */
    @Override
    public List<Mascota> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Mascota p ORDER BY p.nombre" , Mascota.class)
                .getResultList();
    }

    /**
     * Busca una mascota por su nombre y el nombre de su dueño.
     * Si hay varias que coinciden, devuelve la de menor id (la más antigua).
     *
     * @param nombre      nombre de la mascota
     * @param nombreDueno nombre del dueño
     * @return la mascota, o {@link Optional#empty()} si no existe
     */
    public Optional<Mascota> findByNombreAndDueno(String nombre, String nombreDueno) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Mascota m WHERE m.nombre = :nombre AND m.nombreDueno = :dueno ORDER BY m.id", Mascota.class)
                .setParameter("nombre", nombre)
                .setParameter("dueno", nombreDueno)
                .setMaxResults(1) // si ya hay duplicados, se usa la más antigua
                .uniqueResultOptional();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Mascota save(Mascota m) {
        Session session = sessionFactory.getCurrentSession();
        if (m.getId() == null) {
            session.persist(m);
            return m;
        }
        return session.merge(m);
    }

    /**
     * Elimina la mascota y, por la cascada, también sus visitas.
     *
     * @param m mascota a eliminar
     */
    @Override
    public void delete(Mascota m) {
        sessionFactory.getCurrentSession().remove(m);
    }
}
