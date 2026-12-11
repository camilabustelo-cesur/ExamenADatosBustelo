package repositories;

import models.Mascota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class MascotaRepository implements Repository <Mascota, Integer>{

    private final SessionFactory sessionFactory;
    public MascotaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Mascota> findById(Integer id) {
        return Optional.ofNullable(sessionFactory
                .getCurrentSession().find(Mascota.class, id));
    }

    @Override
    public List<Mascota> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Mascota p ORDER BY p.nombre" , Mascota.class)
                .getResultList();
    }

    public Optional<Mascota> findByNombreAndDueno(String nombre, String nombreDueno) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Mascota m WHERE m.nombre = :nombre AND m.nombreDueno = :dueno ORDER BY m.id", Mascota.class)
                .setParameter("nombre", nombre)
                .setParameter("dueno", nombreDueno)
                .setMaxResults(1) // si ya hay duplicados, se usa la más antigua
                .uniqueResultOptional();
    }

    @Override
    public Mascota save(Mascota m) {
        Session session = sessionFactory.getCurrentSession();
        if (m.getId() == null) {
            session.persist(m);
            return m;
        }
        return session.merge(m);
    }

    @Override
    public void delete(Mascota m) {
        sessionFactory.getCurrentSession().remove(m);
    }
}
