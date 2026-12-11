package services;

import jdbc.MascotaDAO;
import jdbc.VisitaDAO;
import models.Mascota;
import models.Visita;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Lógica de negocio implementada con JDBC: importación de mascotas (H3),
 * registro transaccional de visitas (H4) y facturación por mascota (H5).
 */
public class  JDBCService {

    /** Origen de conexiones, para las operaciones que gestionan su propia transacción. */
    private final DataSource dataSource;
    /** DAO de mascotas. */
    private final MascotaDAO mascotaDAO;
    /** DAO de visitas. */
    private final VisitaDAO visitaDAO;

    /**
     * Crea el servicio.
     *
     * @param dataSource origen de las conexiones
     * @param mascotaDAO DAO de mascotas
     * @param visitaDAO  DAO de visitas
     */
    public JDBCService(DataSource dataSource, MascotaDAO mascotaDAO, VisitaDAO visitaDAO) {
        this.dataSource = dataSource;
        this.mascotaDAO = mascotaDAO;
        this.visitaDAO = visitaDAO;
    }

    /**
     * Inserta en la BD las mascotas que no existan (mismo nombre y mismo dueño),
     * junto con sus visitas. Las mascotas ya existentes se omiten.
     * <p>
     * No es transaccional: cada inserción se confirma por separado.
     *
     * @param mascotas mascotas a importar, con sus visitas
     * @return número de mascotas insertadas
     */
    public int importarMascotas(List<Mascota> mascotas) {
        int insertadas = 0;
        for (Mascota m : mascotas) {
            if (mascotaDAO.existe(m.getNombre(), m.getNombreDueno())) {
                System.out.println("Ya existe, se omite: " + m.getNombre() + " (" + m.getNombreDueno() + ")");
                continue;
            }

            mascotaDAO.save(m); // asigna el id generado por la BD

            for (Visita v : m.getVisitas()) {
                v.setMascota(m);
                visitaDAO.save(v);
            }
            insertadas++;
        }
        return insertadas;
    }

    /**
     * Registra una visita para la mascota indicada y actualiza su ultima_visita,
     * todo dentro de una misma transacción. {@code ultima_visita} solo cambia si la
     * nueva fecha es posterior a la que ya tenía (o no tenía ninguna).
     *
     * @param fecha     fecha de la visita
     * @param motivo    motivo de la visita; puede ser nulo
     * @param importe   importe cobrado
     * @param mascotaId id de la mascota
     * @return la visita registrada, con el id generado por la BD y una mascota con solo el id
     * @throws IllegalArgumentException si la fecha o el importe son nulos, o la mascota no existe
     * @throws RuntimeException         si hay un error SQL (se hace rollback)
     */
    public Visita registrarVisita(LocalDate fecha, String motivo, BigDecimal importe, int mascotaId) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        if (importe == null) {
            throw new IllegalArgumentException("El importe no puede ser nulo");
        }

        String sqlExiste = "SELECT 1 FROM mascota WHERE id = ?";
        String sqlInsert = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";
        // Solo se actualiza si la nueva fecha es posterior (o no había ninguna)
        String sqlUpdate = "UPDATE mascota SET ultima_visita = ? " +
                "WHERE id = ? AND (ultima_visita IS NULL OR ultima_visita < ?)";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Comprobar que la mascota existe
                try (PreparedStatement ps = conn.prepareStatement(sqlExiste)) {
                    ps.setInt(1, mascotaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("No existe la mascota con id " + mascotaId);
                        }
                    }
                }

                // 2. Insertar la visita
                Visita visita = new Visita();
                visita.setFecha(fecha);
                visita.setMotivo(motivo);
                visita.setImporte(importe);

                try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setObject(1, fecha);
                    ps.setString(2, motivo);
                    ps.setBigDecimal(3, importe);
                    ps.setInt(4, mascotaId);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            visita.setId(rs.getInt(1));
                        }
                    }
                }

                // 3. Actualizar ultima_visita de la mascota
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                    ps.setObject(1, fecha);
                    ps.setInt(2, mascotaId);
                    ps.setObject(3, fecha);
                    ps.executeUpdate();
                }

                conn.commit();

                Mascota mascota = new Mascota();
                mascota.setId(mascotaId);
                visita.setMascota(mascota);
                return visita;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al registrar la visita", e);
        }
    }

    /**
     * Imprime por pantalla la suma de los importes de todas las visitas de la mascota indicada.
     *
     * @param mascotaId id de la mascota
     * @return el total facturado (0 si no tiene visitas o no existe)
     * @throws RuntimeException si hay un error SQL
     */
    public BigDecimal facturacionPorMascota(int mascotaId) {
        String sql = "SELECT m.nombre, SUM(v.importe) AS total " +
                "FROM mascota m LEFT JOIN visita v ON v.mascota_id = m.id " +
                "WHERE m.id = ? GROUP BY m.id, m.nombre";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mascotaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("No existe la mascota con id " + mascotaId);
                    return BigDecimal.ZERO;
                }
                BigDecimal total = rs.getBigDecimal("total");
                if (total == null) { // mascota sin visitas: SUM devuelve NULL
                    total = BigDecimal.ZERO;
                }
                System.out.println("Facturación total de " + rs.getString("nombre")
                        + " (id " + mascotaId + "): " + total + " €");
                return total;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al calcular la facturación", e);
        }
    }
}
