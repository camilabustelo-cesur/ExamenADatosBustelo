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

/**
 * Punto de entrada de la aplicación de gestión de la clínica veterinaria.
 * <p>
 * Ejecuta en orden las historias del examen:
 * <ol>
 *   <li>H1: lee las mascotas de {@code mascotas.json}.</li>
 *   <li>H3: las importa en la base de datos con JDBC.</li>
 *   <li>H4: registra una visita nueva de forma transaccional.</li>
 *   <li>H5: muestra la facturación total de una mascota.</li>
 *   <li>H2: genera la agenda de un día en {@code informe.txt}.</li>
 *   <li>H6: guarda una mascota con sus visitas usando Hibernate.</li>
 *   <li>H7: muestra la ficha completa de una mascota.</li>
 *   <li>H8: mueve una visita de una mascota a otra.</li>
 *   <li>H9: lista las visitas con importe superior a una cantidad.</li>
 * </ol>
 */
public class Main {

    /**
     * Ejecuta la demostración completa de la aplicación.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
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
