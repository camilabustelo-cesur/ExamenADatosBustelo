package services;

import models.Mascota;
import models.Visita;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import repositories.MascotaRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ServicioHibernate {

    private final SessionFactory sessionFactory;
    private final MascotaRepository mascotaRepository;

    public ServicioHibernate(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.mascotaRepository = new MascotaRepository(sessionFactory);
    }

    /**
     * Guarda una mascota nueva junto con sus visitas en una sola transacción.
     * Gracias a cascade = CascadeType.ALL en Mascota.visitas, el persist de la
     * mascota inserta también todas sus visitas. Además, actualiza ultima_visita
     * de la mascota con la fecha de su visita más reciente.
     *
     * @return la mascota guardada, con su id y los de sus visitas generados por la BD
     */
    public Mascota guardarMascotaConVisitas(Mascota mascota, List<Visita> visitas) {
        // Copia por si 'visitas' es la misma lista que mascota.getVisitas()
        List<Visita> nuevasVisitas = visitas == null ? List.of() : new ArrayList<>(visitas);

        Transaction tx = sessionFactory.getCurrentSession().beginTransaction();
        try {
            mascota.setId(null); // es nueva: el id lo genera la BD
            mascota.getVisitas().clear();
            for (Visita v : nuevasVisitas) {
                v.setId(null);
                mascota.addVisita(v); // enlaza visita <-> mascota
            }

            // ultima_visita = fecha de la visita más reciente (va en el mismo INSERT)
            nuevasVisitas.stream()
                    .map(Visita::getFecha)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .ifPresent(ultima -> {
                        if (mascota.getUltimaVisita() == null || ultima.isAfter(mascota.getUltimaVisita())) {
                            mascota.setUltimaVisita(ultima);
                        }
                    });

            Mascota guardada = mascotaRepository.save(mascota); // persist + cascade a visitas
            tx.commit();
            return guardada;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
}
