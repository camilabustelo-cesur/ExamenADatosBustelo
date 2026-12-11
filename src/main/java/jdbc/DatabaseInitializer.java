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

public class DatabaseInitializer {

    public static void init(){
        ejecutarScript("veterinaria.sql");
    }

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