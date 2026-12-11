import models.Mascota;
import models.Visita;
import jdbc.DataSourceFactory;
import jdbc.MascotaDAO;
import jdbc.VisitaDAO;
import services.FicherosService;
import services.JDBCService;
import services.ServicioHibernate;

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

        Visita nueva = jdbcService.registrarVisita(LocalDate.now(), "Revisión", new BigDecimal("30.00"), 8);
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

        // Hibernate: guardar una mascota nueva con sus visitas en una sola operación
        var servicioHibernate = new ServicioHibernate(SessionFactoryProvider.getSessionFactory());

        Mascota toby = new Mascota();
        toby.setNombre("Silvestre");
        toby.setEspecie("Gatito");
        toby.setFechaNacimiento(LocalDate.of(2023, 1, 10));
        toby.setNombreDueno("Camila Bustelo");
        toby.setTelefonoDueno("600111222");

        Visita v1 = new Visita();
        v1.setFecha(LocalDate.of(2026, 3, 1));
        v1.setMotivo("Primera revisión");
        v1.setImporte(new BigDecimal("25.00"));

        Visita v2 = new Visita();
        v2.setFecha(LocalDate.of(2026, 6, 15));
        v2.setMotivo("Vacunación");
        v2.setImporte(new BigDecimal("40.00"));

        Mascota guardada = servicioHibernate.guardarMascotaConVisitas(toby, List.of(v1, v2));
        System.out.println("Mascota guardada con id " + guardada.getId()
                + " y " + guardada.getVisitas().size() + " visitas");

        System.out.println(servicioHibernate.fichaMascota(guardada.getId()));

        System.out.println(servicioHibernate.fichaMascota(2));
        servicioHibernate.moverVisita(25, 2);
        System.out.println(servicioHibernate.fichaMascota(2));

        System.out.println(servicioHibernate.visitasConImporteSuperiorA(new BigDecimal("30")));

    }
}
