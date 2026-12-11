package services;

import models.Mascota;
import models.Visita;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import repositories.MascotaRepository;
import repositories.VisitaRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Lógica de negocio implementada con Hibernate: guardar una mascota con sus
 * visitas (H6), ficha completa (H7), mover una visita (H8) y listar visitas por
 * importe (H9).
 * <p>
 * Cada método abre su propia transacción sobre la sesión actual
 * ({@code current_session_context_class = thread}) y hace rollback si falla.
 */
public class ServicioHibernate {

    /** Fábrica de sesiones de Hibernate. */
    private final SessionFactory sessionFactory;
    /** Repositorio de mascotas. */
    private final MascotaRepository mascotaRepository;

    /**
     * Crea el servicio.
     *
     * @param sessionFactory fábrica de sesiones de Hibernate
     */
    public ServicioHibernate(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        this.mascotaRepository = new MascotaRepository(sessionFactory);
    }

    /**
     * Guarda una mascota junto con sus visitas en una sola transacción.
     * <ul>
     *   <li>Si ya existe una mascota con el mismo nombre y dueño, la actualiza y le
     *       añade solo las visitas que no tenga ya (misma fecha y motivo).</li>
     *   <li>Si no existe, la inserta con todas sus visitas (cascade = CascadeType.ALL).</li>
     * </ul>
     * En ambos casos, ultima_visita queda con la fecha de su visita más reciente.
     *
     * @param mascota datos de la mascota
     * @param visitas visitas a guardar; {@code null} equivale a lista vacía
     * @return la mascota guardada o actualizada
     */
    public Mascota guardarMascotaConVisitas(Mascota mascota, List<Visita> visitas) {
        // Copia por si 'visitas' es la misma lista que mascota.getVisitas()
        List<Visita> nuevasVisitas = visitas == null ? List.of() : new ArrayList<>(visitas);

        Transaction tx = sessionFactory.getCurrentSession().beginTransaction();
        try {
            Optional<Mascota> existente =
                    mascotaRepository.findByNombreAndDueno(mascota.getNombre(), mascota.getNombreDueno());

            final Mascota destino;
            if (existente.isPresent()) {
                // ACTUALIZAR: la entidad cargada está gestionada por la sesión;
                // sus cambios se guardan al hacer commit
                destino = existente.get();
                destino.setEspecie(mascota.getEspecie());
                destino.setFechaNacimiento(mascota.getFechaNacimiento());
                destino.setTelefonoDueno(mascota.getTelefonoDueno());

                for (Visita v : nuevasVisitas) {
                    boolean yaExiste = destino.getVisitas().stream().anyMatch(e ->
                            Objects.equals(e.getFecha(), v.getFecha())
                                    && Objects.equals(e.getMotivo(), v.getMotivo()));
                    if (!yaExiste) {
                        v.setId(null);
                        destino.addVisita(v); // cascade ALL: se inserta al hacer commit
                    }
                }
            } else {
                // NUEVA: el id lo genera la BD
                mascota.setId(null);
                mascota.getVisitas().clear();
                for (Visita v : nuevasVisitas) {
                    v.setId(null);
                    mascota.addVisita(v); // enlaza visita <-> mascota
                }
                destino = mascota;
            }

            // ultima_visita = fecha de la visita más reciente de la mascota
            destino.getVisitas().stream()
                    .map(Visita::getFecha)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .ifPresent(ultima -> {
                        if (destino.getUltimaVisita() == null || ultima.isAfter(destino.getUltimaVisita())) {
                            destino.setUltimaVisita(ultima);
                        }
                    });

            Mascota guardada = mascotaRepository.save(destino); // persist si es nueva, merge si ya existía
            tx.commit();
            return guardada;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Construye la ficha completa de una mascota: sus datos y la lista de sus
     * visitas ordenadas por fecha (fecha, motivo e importe).
     *
     * @param id id de la mascota
     * @return la ficha en texto, lista para imprimir
     * @throws IllegalArgumentException si no existe la mascota
     */
    public String fichaMascota(int id){
        Session session = sessionFactory.getCurrentSession();
        Transaction tx = session.beginTransaction();

        try {
            Mascota m = mascotaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("No existe mascota para el id " + id));

            // La ficha se construye antes del commit: las visitas son LAZY y
            // solo se pueden cargar mientras la sesión sigue abierta
            StringBuilder sb = new StringBuilder();
            sb.append("=== FICHA DE MASCOTA ===\n")
                    .append("Id: ").append(m.getId()).append('\n')
                    .append("Nombre: ").append(m.getNombre()).append('\n')
                    .append("Especie: ").append(m.getEspecie()).append('\n')
                    .append("Fecha de nacimiento: ").append(m.getFechaNacimiento()).append('\n')
                    .append("Dueño: ").append(m.getNombreDueno()).append('\n')
                    .append("Teléfono: ").append(m.getTelefonoDueno()).append('\n')
                    .append("Última visita: ").append(m.getUltimaVisita()).append('\n')
                    .append("--- Visitas (").append(m.getVisitas().size()).append(") ---\n");

            if (m.getVisitas().isEmpty()) {
                sb.append("Sin visitas registradas\n");
            } else {
                m.getVisitas().stream()
                        .sorted(Comparator.comparing(Visita::getFecha))
                        .forEach(v -> sb.append("  ").append(v.getFecha())
                                .append(" | ").append(v.getMotivo())
                                .append(" | ").append(v.getImporte()).append(" €\n"));
            }

            tx.commit();
            return sb.toString();

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Corrige una visita registrada con la mascota equivocada: la quita de su
     * mascota actual y la asigna a la mascota destino, manteniendo su fecha,
     * motivo e importe. Recalcula ultima_visita de ambas mascotas.
     *
     * @param idVisita         id de la visita a mover
     * @param idMascotaDestino id de la mascota a la que pasa la visita
     * @return la visita ya asignada a la mascota destino
     * @throws IllegalArgumentException si no existe la visita o la mascota destino,
     *                                  o si la visita ya pertenece a esa mascota
     */
    public Visita moverVisita(int idVisita, int idMascotaDestino) {
        Transaction tx = sessionFactory.getCurrentSession().beginTransaction();
        try {
            Visita visita = new VisitaRepository(sessionFactory).findById(idVisita)
                    .orElseThrow(() -> new IllegalArgumentException("No existe visita con id " + idVisita));
            Mascota destino = mascotaRepository.findById(idMascotaDestino)
                    .orElseThrow(() -> new IllegalArgumentException("No existe mascota con id " + idMascotaDestino));
            Mascota origen = visita.getMascota();

            if (origen.getId().equals(destino.getId())) {
                throw new IllegalArgumentException("La visita ya pertenece a la mascota " + idMascotaDestino);
            }

            origen.removeVisita(visita);  // la quita de la mascota anterior (no la borra: no hay orphanRemoval)
            destino.addVisita(visita);    // visita.setMascota(destino) -> UPDATE visita SET mascota_id

            // Recalcular ultima_visita de ambas mascotas según sus visitas actuales
            origen.setUltimaVisita(origen.getVisitas().stream()
                    .map(Visita::getFecha)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .orElse(null));
            destino.setUltimaVisita(destino.getVisitas().stream()
                    .map(Visita::getFecha)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .orElse(null));

            tx.commit();
            return visita;

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    /**
     * Lista las visitas cuyo importe supera el importe indicado, ordenadas de
     * mayor a menor importe, con su fecha, motivo, importe, mascota y dueño.
     *
     * @param importeMinimo importe que deben superar (estrictamente) las visitas
     * @return el listado en texto, listo para imprimir
     * @throws IllegalArgumentException si el importe es nulo
     */
    public String visitasConImporteSuperiorA(BigDecimal importeMinimo) {
        if (importeMinimo == null) {
            throw new IllegalArgumentException("El importe no puede ser nulo");
        }

        Session session = sessionFactory.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            // JOIN FETCH: carga la mascota (LAZY) en la misma consulta
            List<Visita> visitas = session.createQuery(
                            "FROM Visita v JOIN FETCH v.mascota m " +
                                    "WHERE v.importe > :importe " +
                                    "ORDER BY v.importe DESC", Visita.class)
                    .setParameter("importe", importeMinimo)
                    .getResultList();

            StringBuilder sb = new StringBuilder();
            sb.append("=== VISITAS CON IMPORTE SUPERIOR A ").append(importeMinimo).append(" € ===\n");
            if (visitas.isEmpty()) {
                sb.append("No hay visitas que superen ese importe\n");
            } else {
                for (Visita v : visitas) {
                    sb.append(v.getFecha())
                            .append(" | ").append(v.getMotivo())
                            .append(" | ").append(v.getImporte()).append(" €")
                            .append(" | Mascota: ").append(v.getMascota().getNombre())
                            .append(" | Dueño: ").append(v.getMascota().getNombreDueno())
                            .append('\n');
                }
            }

            tx.commit();
            return sb.toString();

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
}
