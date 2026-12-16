package ar.edu.unrn.historiaclinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "prescripcion")
@Getter
@NoArgsConstructor
public class Prescripcion {
    @Id
    private String id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Paciente paciente;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Profesional profesional;
    private String medicamento;
    private double dosis;
    private String unidad;
    private String frecuencia;
    @Column(length = 1000)
    private String indicacion;
    private Instant fecha;

    public Prescripcion(Paciente paciente, Profesional profesional, String medicamento, double dosis,
                        String unidad, String frecuencia, String indicacion, Instant fecha) {
        this.id = UUID.randomUUID().toString();
        this.paciente = paciente;
        this.profesional = profesional;
        this.medicamento = medicamento;
        this.dosis = dosis;
        this.unidad = unidad;
        this.frecuencia = frecuencia;
        this.indicacion = indicacion;
        this.fecha = fecha;
    }
}
