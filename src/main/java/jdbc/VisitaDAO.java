package jdbc;

import models.Mascota;
import models.Visita;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VisitaDAO implements DAO<Visita> {

    private static final String SELECT_BASE =
            "SELECT v.id, v.fecha, v.motivo, v.importe, v.mascota_id, " +
            "m.nombre, m.especie, m.nombre_dueno " +
            "FROM visita v JOIN mascota m ON v.mascota_id = m.id";

    private final DataSource dataSource;

    public VisitaDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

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
