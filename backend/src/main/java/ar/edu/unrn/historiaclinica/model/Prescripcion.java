package ar.edu.unrn.historiaclinica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Document("prescripciones")
@Getter
@NoArgsConstructor
public class Prescripcion {
    @Id
    private String id;
    @DocumentReference
    private Paciente paciente;
    @DocumentReference
    private Profesional profesional;
    private String medicamento;
    private double dosis;
    private String unidad;
    private String frecuencia;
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
