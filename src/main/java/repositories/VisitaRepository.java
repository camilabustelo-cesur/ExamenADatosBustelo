package repositories;

import models.Visita;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class VisitaRepository implements Repository<Visita, Integer> {

    private final SessionFactory sessionFactory;

    public VisitaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Visita> findById(Integer id) {
        return Optional.ofNullable(sessionFactory
                .getCurrentSession().find(Visita.class, id));
    }

    @Override
    public List<Visita> findAll() {
        // join fetch: carga la mascota en la misma consulta (la relación es LAZY)
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Visita v JOIN FETCH v.mascota m ORDER BY v.fecha, m.nombre", Visita.class)
                .getResultList();
    }

    public List<Visita> findByFecha(LocalDate fecha) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Visita v JOIN FETCH v.mascota m WHERE v.fecha = fecha ORDER BY m.nombre", Visita.class)
               // .setParameter("fecha", fecha)
                .getResultList();
    }

    @Override
    public Visita save(Visita v) {
        Session session = sessionFactory.getCurrentSession();
        if (v.getId() == null) {
            session.persist(v);
            return v;
        }
        return session.merge(v);
    }

    @Override
    public void delete(Visita v) {
        sessionFactory.getCurrentSession().remove(v);
    }
}
