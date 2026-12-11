package models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad JPA de una mascota de la clínica (tabla {@code ad.mascota}).
 * <p>
 * Una mascota tiene varias {@link Visita}s. La relación es bidireccional, se
 * carga de forma perezosa (LAZY) y propaga todas las operaciones en cascada.
 * Los getters, setters y constructores los genera Lombok.
 */
@Data
@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mascota", schema = "ad")
public class Mascota {
    /** Identificador, autoincremental en la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    /** Nombre de la mascota (máx. 50 caracteres). */
    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    /** Especie de la mascota, por ejemplo "Perro" o "Gato" (máx. 30 caracteres). */
    @Column(name = "especie", nullable = false, length = 30)
    private String especie;

    /** Fecha de nacimiento; puede ser nula. */
    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    /** Nombre del dueño (máx. 80 caracteres). Junto con {@link #nombre} identifica a la mascota. */
    @Column(name = "nombre_dueno", nullable = false, length = 80)
    private String nombreDueno;

    /** Teléfono del dueño; puede ser nulo. */
    @Column(name = "telefono_dueno", length = 20)
    private String telefonoDueno;

    /** Fecha de la visita más reciente; nula si no tiene visitas. */
    @Column(name = "ultima_visita")
    private LocalDate ultimaVisita;

    /** Visitas de la mascota (lado inverso de {@link Visita#getMascota()}). */
    @OneToMany(mappedBy = "mascota", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Visita> visitas = new ArrayList<>();

    /**
     * Añade una visita a la mascota y enlaza los dos lados de la relación.
     *
     * @param visita visita a añadir
     */
    public void addVisita(Visita visita) {
        visitas.add(visita);
        visita.setMascota(this);
    }

    /**
     * Quita una visita de la mascota y deja la visita sin mascota.
     * No borra la visita de la base de datos.
     *
     * @param visita visita a quitar
     */
    public void removeVisita(Visita visita) {
        visitas.remove(visita);
        visita.setMascota(null);
    }

    /**
     * Representación en texto de la mascota, sin sus visitas
     * (así se evita cargar la colección LAZY y la recursión con {@link Visita}).
     *
     * @return los datos de la mascota en una línea
     */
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