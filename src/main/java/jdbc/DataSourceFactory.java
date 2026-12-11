package jdbc;

import com.mysql.cj.jdbc.MysqlDataSource;

import javax.sql.DataSource;

public class DataSourceFactory {
    private static final String URL = "jdbc:mysql://localhost:3311/ad";
    private static final String USER = System.getenv("USER");
    private static final String PASSWORD = System.getenv("PASSWORD");

    private static DataSource dataSource = null;

    private DataSourceFactory() {}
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