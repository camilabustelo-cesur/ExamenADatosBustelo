import models.Mascota;
import models.Visita;
import jdbc.DataSourceFactory;
import jdbc.MascotaDAO;
import jdbc.VisitaDAO;
import services.FicherosService;
import services.JDBCService;

import javax.sql.DataSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        var ficherosService = new FicherosService();
        var mascotas = ficherosService.leerMascotas("mascotas.json");
        System.out.println("Mascotas leídas del archivo JSON:");
        for (var mascota : mascotas) {
            System.out.println(mascota);
        }

        DataSource ds = DataSourceFactory.getDataSource();
        var jdbcService = new JDBCService(ds, new MascotaDAO(ds), new VisitaDAO(ds));
        int insertadas = jdbcService.importarMascotas(mascotas);
        System.out.println("Mascotas insertadas: " + insertadas);

        Visita nueva = jdbcService.registrarVisita(LocalDate.now(), "Revisión", new BigDecimal("30.00"), 1);
        System.out.println("Visita registrada con id " + nueva.getId() + " para la mascota " + nueva.getMascota().getId());

        jdbcService.facturacionPorMascota(2);


        List<Visita> visitas = new ArrayList<>();
        for (Mascota mascota : mascotas) {
            for (Visita visita : mascota.getVisitas()) {
                visita.setMascota(mascota);
                visitas.add(visita);
            }
        }

        LocalDate fecha = LocalDate.of(2026, 5, 18);
        ficherosService.generarAgenda("informe.txt", visitas, LocalDate.of(2026, 5, 18));
        System.out.println("Agenda generada para " + fecha + " en informe.txt");


    }
}
