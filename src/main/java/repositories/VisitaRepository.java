package repositories;

import models.Visita;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio Hibernate de {@link Visita}.
 * Debe usarse dentro de una transacción abierta.
 */
public class VisitaRepository implements Repository<Visita, Integer> {

    /** Fábrica de la que se obtiene la sesión actual. */
    private final SessionFactory sessionFactory;

    /**
     * Crea el repositorio.
     *
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public VisitaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Visita> findById(Integer id) {
        return Optional.ofNullable(sessionFactory
                .getCurrentSession().find(Visita.class, id));
    }

    /**
     * Devuelve todas las visitas con su mascota ya cargada,
     * ordenadas por fecha y nombre de mascota.
     *
     * @return lista de visitas (vacía si no hay ninguna)
     */
    @Override
    public List<Visita> findAll() {
        // join fetch: carga la mascota en la misma consulta (la relación es LAZY)
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Visita v JOIN FETCH v.mascota m ORDER BY v.fecha, m.nombre", Visita.class)
                .getResultList();
    }

    /**
     * Pensado para devolver las visitas de un día con su mascota cargada,
     * ordenadas por nombre de mascota.
     * <p>
     * <b>Atención:</b> el parámetro {@code fecha} no se usa todavía (la línea
     * {@code setParameter} está comentada y la consulta compara {@code v.fecha = fecha}),
     * así que el método no filtra correctamente por día.
     *
     * @param fecha día de las visitas
     * @return lista de visitas
     */
    public List<Visita> findByFecha(LocalDate fecha) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Visita v JOIN FETCH v.mascota m WHERE v.fecha = fecha ORDER BY m.nombre", Visita.class)
               // .setParameter("fecha", fecha)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Visita save(Visita v) {
        Session session = sessionFactory.getCurrentSession();
        if (v.getId() == null) {
            session.persist(v);
            return v;
        }
        return session.merge(v);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Visita v) {
        sessionFactory.getCurrentSession().remove(v);
    }
}
