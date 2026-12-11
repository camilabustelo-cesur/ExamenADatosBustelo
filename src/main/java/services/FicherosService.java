package services;

import models.Mascota;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.List;

public class FicherosService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Mascota> leerMascotas(String ruta) {
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta no puede ser nula o vacía");
        }
        return objectMapper.readValue(new File(ruta), new TypeReference<List<Mascota>>() {});
    }
}
