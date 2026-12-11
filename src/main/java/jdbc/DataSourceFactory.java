package jdbc;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

/**
 * Fábrica del {@link DataSource} de MySQL usado por la capa JDBC.
 * <p>
 * Se conecta a {@code jdbc:mysql://localhost:3311/ad} con las credenciales de las
 * variables de entorno {@code USER} y {@code PASSWORD}. El DataSource se crea una
 * sola vez (inicialización perezosa) y se reutiliza.
 */
public class DataSourceFactory {
    /** URL JDBC de la base de datos. */
    private static final String URL = "jdbc:mysql://localhost:3311/ad";
    /** Usuario de la base de datos, leído de la variable de entorno {@code USER}. */
    private static final String USER = System.getenv("USER");
    /** Contraseña de la base de datos, leída de la variable de entorno {@code PASSWORD}. */
    private static final String PASSWORD = System.getenv("PASSWORD");

    /** Instancia única del DataSource; se crea en la primera llamada. */
    private static DataSource dataSource = null;

    /** Constructor privado: clase de utilidad, no se instancia. */
    private DataSourceFactory() {}

    /**
     * Devuelve el DataSource, creándolo la primera vez.
     *
     * @return el {@link DataSource} de MySQL
     * @throws RuntimeException si faltan las variables de entorno {@code USER} o {@code PASSWORD}
     */
    public static DataSource getDataSource() {
        if (dataSource == null) {
            if (USER == null || PASSWORD == null) {
                throw new RuntimeException("Faltan las variables de entorno");
            }
            MysqlDataSource ds = new MysqlDataSource();
            ds.setURL(URL);
            ds.setUser(USER);
            ds.setPassword(PASSWORD);
            dataSource = ds;
        } return  dataSource;
    }
}