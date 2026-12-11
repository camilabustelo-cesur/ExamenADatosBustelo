package models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad JPA de una visita a la clínica (tabla {@code ad.visita}).
 * <p>
 * Cada visita pertenece a una única {@link Mascota}, que se carga de forma perezosa (LAZY).
 * Los getters y setters los genera Lombok.
 */
@Getter
@Setter
@Entity
@Table(name = "visita", schema = "ad")
public class Visita {
    /** Identificador, autoincremental en la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    /** Fecha de la visita. */
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    /** Motivo de la visita (máx. 100 caracteres); puede ser nulo. */
    @Column(name = "motivo", length = 100)
    private String motivo;

    /** Importe cobrado, con 2 decimales. */
    @Column(name = "importe", nullable = false, precision = 8, scale = 2)
    private BigDecimal importe;

    /** Mascota a la que pertenece la visita (lado propietario de la relación). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mascota_id", nullable = false)
    private Mascota mascota;


    /**
     * Representación en texto de la visita, incluida su mascota.
     *
     * @return los datos de la visita en una línea
     */
    public String toString(){
        return "Visita{" +
                "id=" + id +
                ", fecha='" + fecha + '\'' +
                ", motivo='" + motivo + '\'' +
                ", importe=" + importe +
                ", mascota='" + mascota +
                '}';
    }
}