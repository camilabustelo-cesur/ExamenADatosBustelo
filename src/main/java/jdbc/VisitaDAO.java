package jdbc;

import models.Mascota;
import models.Visita;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO JDBC para la tabla {@code visita}.
 * <p>
 * Las consultas hacen JOIN con {@code mascota} para devolver cada visita con una
 * mascota parcial (id, nombre, especie y dueño).
 */
public class VisitaDAO implements DAO<Visita> {

    /** SELECT común de visitas unidas a su mascota; se completa con WHERE/ORDER BY. */
    private static final String SELECT_BASE =
            "SELECT v.id, v.fecha, v.motivo, v.importe, v.mascota_id, " +
            "m.nombre, m.especie, m.nombre_dueno " +
            "FROM visita v JOIN mascota m ON v.mascota_id = m.id";

    /** Origen de las conexiones a la base de datos. */
    private final DataSource dataSource;

    /**
     * Crea el DAO.
     *
     * @param dataSource origen de las conexiones
     */
    public VisitaDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Convierte la fila actual de un {@link ResultSet} en una {@link Visita}
     * con su mascota parcial.
     *
     * @param rs resultado posicionado en la fila a leer
     * @return la visita con los datos de la fila
     * @throws SQLException si falla la lectura de alguna columna
     */
    private Visita mapear(ResultSet rs) throws SQLException {
        Visita v = new Visita();
        v.setId(rs.getInt("id"));
        v.setFecha(rs.getObject("fecha", LocalDate.class));
        v.setMotivo(rs.getString("motivo"));
        v.setImporte(rs.getBigDecimal("importe"));

        Mascota m = new Mascota();
        m.setId(rs.getInt("mascota_id"));
        m.setNombre(rs.getString("nombre"));
        m.setEspecie(rs.getString("especie"));
        m.setNombreDueno(rs.getString("nombre_dueno"));
        v.setMascota(m);

        return v;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Visita> findById(int id) {
        String sql = SELECT_BASE + " WHERE v.id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Devuelve todas las visitas ordenadas por fecha y nombre de mascota.
     *
     * @return lista de visitas (vacía si no hay ninguna)
     */
    @Override
    public List<Visita> findAll() {
        String sql = SELECT_BASE + " ORDER BY v.fecha, m.nombre";
        List<Visita> visitas = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                visitas.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return visitas;
    }

    /**
     * Devuelve las visitas de un día, ordenadas por nombre de mascota.
     *
     * @param fecha día de las visitas
     * @return lista de visitas de ese día (vacía si no hay ninguna)
     */
    public List<Visita> findByFecha(LocalDate fecha) {
        String sql = SELECT_BASE + " WHERE v.fecha = ? ORDER BY m.nombre";
        List<Visita> visitas = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, fecha);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    visitas.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return visitas;
    }

    /**
     * Inserta la visita y le asigna el id generado.
     *
     * @param v visita a insertar; debe tener una mascota con id
     * @return la misma visita, con su id asignado
     * @throws IllegalArgumentException si la visita no tiene mascota o la mascota no tiene id
     */
    @Override
    public Visita save(Visita v) {
        if (v.getMascota() == null || v.getMascota().getId() == null) {
            throw new IllegalArgumentException("La visita debe tener una mascota con id");
        }
        String sql = "INSERT INTO visita (fecha, motivo, importe, mascota_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, v.getFecha());
            ps.setString(2, v.getMotivo());
            ps.setBigDecimal(3, v.getImporte());
            ps.setInt(4, v.getMascota().getId());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    v.setId(rs.getInt(1));
                }
            }
            return v;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Actualiza fecha, motivo, importe y mascota de la visita.
     *
     * @param v visita con los datos nuevos; debe tener id y una mascota con id
     * @throws IllegalArgumentException si la visita no tiene mascota o la mascota no tiene id
     * @throws RuntimeException         si no se actualiza ningún registro
     */
    @Override
    public void update(Visita v) {
        if (v.getMascota() == null || v.getMascota().getId() == null) {
            throw new IllegalArgumentException("La visita debe tener una mascota con id");
        }
        String sql = "UPDATE visita SET fecha=?, motivo=?, importe=?, mascota_id=? WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, v.getFecha());
            ps.setString(2, v.getMotivo());
            ps.setBigDecimal(3, v.getImporte());
            ps.setInt(4, v.getMascota().getId());
            ps.setInt(5, v.getId());

            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("No se pudo actualizar la visita " + v.getId());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM visita WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("No se pudo eliminar la visita " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
