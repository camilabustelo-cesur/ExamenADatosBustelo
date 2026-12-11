import models.Mascota;
import models.Visita;
import services.FicherosService;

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
