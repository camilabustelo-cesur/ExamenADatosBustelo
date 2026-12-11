package services;

import models.Mascota;
import models.Visita;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FicherosService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Mascota> leerMascotas(String ruta) {
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta no puede ser nula o vacía");
        }
        return objectMapper.readValue(new File(ruta), new TypeReference<List<Mascota>>() {});
    }

    public void generarAgenda(String ruta, List<Visita> visitas, LocalDate fecha) {
        if (ruta == null || ruta.isBlank()) {
            throw new IllegalArgumentException("La ruta no puede ser nula o vacía");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        if (visitas == null) {
            visitas = List.of();
        }

        List<String> lineas = new ArrayList<>();
        lineas.add("AGENDA DEL " + fecha);
        lineas.add("========================");

        List<String> detalle = visitas.stream()
                .filter(v -> fecha.equals(v.getFecha()))
                .sorted(Comparator.comparing(v -> v.getMascota().getNombre(), String.CASE_INSENSITIVE_ORDER))
                .map(v -> String.format("Mascota: %s | Motivo: %s",
                        v.getMascota().getNombre(),
                        v.getMotivo() == null ? "-" : v.getMotivo()))
                .toList();

        if (detalle.isEmpty()) {
            lineas.add("No hay visitas para esta fecha.");
        } else {
            lineas.addAll(detalle);
        }
        lineas.add("Total visitas: " + detalle.size());

        try {
            Files.write(Paths.get(ruta), lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir " + ruta, e);
        }
    }

}
