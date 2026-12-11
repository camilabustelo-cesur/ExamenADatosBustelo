package jdbc;

import models.Mascota;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

/**
 * DAO JDBC para la tabla {@code mascota}.
 * <p>
 * Todos los métodos abren y cierran su propia conexión y convierten las
 * {@link SQLException} en {@link RuntimeException}. No carga las visitas de la mascota.
 */
public class MascotaDAO implements DAO<Mascota> {

    /** Origen de las conexiones a la base de datos. */
    private final DataSource dataSource;

    /**
     * Crea el DAO.
     *
     * @param dataSource origen de las conexiones
     */
    public MascotaDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Convierte la fila actual de un {@link ResultSet} en una {@link Mascota}.
     *
     * @param rs resultado posicionado en la fila a leer
     * @return la mascota con los datos de la fila
     * @throws SQLException si falla la lectura de alguna columna
     */
    private Mascota mapear(ResultSet rs) throws SQLException {
        Mascota m = new Mascota();
        m.setId(rs.getInt("id"));
        m.setNombre(rs.getString("nombre"));
        m.setEspecie(rs.getString("especie"));
        m.setFechaNacimiento(rs.getObject("fecha_nacimiento", LocalDate.class));
        m.setNombreDueno(rs.getString("nombre_dueno"));
        m.setTelefonoDueno(rs.getString("telefono_dueno"));
        m.setUltimaVisita(rs.getObject("ultima_visita", LocalDate.class));
        return m;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional <Mascota> findById(int id) {
        String sql = "SELECT * FROM mascota WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)){
            pst.setInt(1,id);
            try (ResultSet rs = pst.executeQuery()){
                if (rs.next()){
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Devuelve todas las mascotas ordenadas por nombre.
     *
     * @return lista de mascotas (vacía si no hay ninguna)
     */
    @Override
    public List<Mascota> findAll() {
        String sql = "SELECT * FROM mascota order by nombre";
        List<Mascota> mascotas = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){
            while (rs.next()) {
                mascotas.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return mascotas;
    }

    /**
     * Comprueba si ya existe una mascota con ese nombre y ese dueño.
     *
     * @param nombre      nombre de la mascota
     * @param nombreDueno nombre del dueño
     * @return {@code true} si existe al menos una mascota que coincida
     */
    public boolean existe(String nombre, String nombreDueno) {
        String sql = "SELECT 1 FROM mascota WHERE nombre = ? AND nombre_dueno = ? LIMIT 1";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, nombreDueno);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Inserta la mascota (sin sus visitas) y le asigna el id generado.
     *
     * @param m mascota a insertar
     * @return la misma mascota, con su id asignado
     */
    @Override
    public Mascota save(Mascota m) {
        String sql = "INSERT INTO mascota (nombre,especie,fecha_nacimiento,nombre_dueno,telefono_dueno,ultima_visita) " +
                "VALUES (?,?,?,?,?,?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ){
            ps.setString(1,m.getNombre());
            ps.setString(2,m.getEspecie());
            ps.setObject(3,m.getFechaNacimiento());
            ps.setString(4,m.getNombreDueno());
            ps.setString(5,m.getTelefonoDueno());
            ps.setObject(6,m.getUltimaVisita());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()){
                if(rs.next()){
                    m.setId(rs.getInt(1));
                }
            }
            return m;
        }  catch (SQLException e) {

            throw new RuntimeException(e);

        }
    }


    /**
     * Actualiza nombre, especie, fecha de nacimiento, dueño y teléfono de la
     * mascota. No modifica {@code ultima_visita}.
     *
     * @param m mascota con los datos nuevos; debe tener id
     * @throws RuntimeException si no se actualiza ningún registro
     */
    @Override
    public void update(Mascota m) {
        String sql = "UPDATE mascota SET nombre=?, especie=?, fecha_nacimiento=?, nombre_dueno=?, telefono_dueno=? WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1,m.getNombre());
            ps.setString(2,m.getEspecie());
            ps.setObject(3,m.getFechaNacimiento());
            ps.setString(4,m.getNombreDueno());
            ps.setString(5,m.getTelefonoDueno());
            ps.setInt(1,m.getId());

            if (ps.executeUpdate() == 0){
                throw new RuntimeException("No se pudo actualizar el registro "+m.getId());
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
        String sql = "DELETE FROM mascota WHERE id=?";
        try(Connection conn = dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setInt(1,id);
            if (ps.executeUpdate() == 0){
                throw new RuntimeException("No se pudo eliminar el registro "+id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
