import services.FicherosService;

public class Main {
    public static void main(String[] args) {

        var ficherosService = new FicherosService();
        var mascotas = ficherosService.leerMascotas("mascotas.json");
        System.out.println("Mascotas leídas del archivo JSON:");
        for (var mascota : mascotas) {
            System.out.println(mascota);
    }
    }
}
