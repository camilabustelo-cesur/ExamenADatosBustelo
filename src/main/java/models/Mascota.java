package models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mascota", schema = "ad")
public class Mascota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "especie", nullable = false, length = 30)
    private String especie;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "nombre_dueno", nullable = false, length = 80)
    private String nombreDueno;

    @Column(name = "telefono_dueno", length = 20)
    private String telefonoDueno;

    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    @OneToMany(mappedBy = "mascota", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Visita> visitas = new ArrayList<>();

    public void addVisita(Visita visita) {
        visitas.add(visita);
        visita.setMascota(this);
    }

    public void removeVisita(Visita visita) {
        visitas.remove(visita);
        visita.setMascota(null);
    }

    public String toString() {
        return "Mascota{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", especie='" + especie + '\'' +
                ", fechaNacimiento=" + fechaNacimiento +
                ", nombreDueno='" + nombreDueno + '\'' +
                ", telefonoDueno='" + telefonoDueno + '\'' +
                ", ultimaVisita=" + ultimaVisita +
                '}';
    }

}