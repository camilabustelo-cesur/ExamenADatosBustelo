package jdbc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Crea el esquema de la base de datos ejecutando el script
 * {@code veterinaria.sql} de los recursos del classpath.
 */
public class DatabaseInitializer {

    /**
     * Ejecuta el script {@code veterinaria.sql}, que crea las tablas
     * {@code mascota} y {@code visita}.
     *
     * @throws RuntimeException si no se encuentra el script o falla alguna sentencia
     */
    public static void init(){
        ejecutarScript("veterinaria.sql");
    }

    /**
     * Lee un script SQL del classpath y ejecuta sus sentencias una a una
     * (separadas por {@code ;}), ignorando las vacías.
     *
     * @param path ruta del script dentro del classpath
     * @throws RuntimeException si el fichero no existe o hay un error de E/S o SQL
     */
    private static void ejecutarScript(String path){
        try (InputStream input = DatabaseInitializer.class.getClassLoader().getResourceAsStream(path)){
            if(input == null){
                throw new RuntimeException("File not found: " + path);
            }
            String sql;

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))){
                sql = reader.lines().collect(Collectors.joining("\n"));
            }
            try (Connection conn = DataSourceFactory.getDataSource().getConnection();
                 Statement st = conn.createStatement()){
                for (String line : sql.split(";")){
                    if(!line.trim().isBlank()){
                        st.execute(line);
                    }
                }
            }
        } catch (IOException | SQLException e) {
            throw new RuntimeException("Error ejecutando " + path, e);
        }
    }
}