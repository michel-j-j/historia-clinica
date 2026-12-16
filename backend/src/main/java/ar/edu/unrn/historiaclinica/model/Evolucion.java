package ar.edu.unrn.historiaclinica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Document("evoluciones")
@Getter
@NoArgsConstructor
public class Evolucion {
    public static final Duration VENTANA_DE_EDICION = Duration.ofMinutes(30);

    @Id
    private String id;
    @DocumentReference
    private Paciente paciente;
    @DocumentReference
    private Profesional profesional;
    private String texto;
    private double peso;
    private Instant creadaEn;

    public Evolucion(Paciente paciente, Profesional profesional, String texto, double peso, Instant creadaEn) {
        validarPeso(peso);
        this.id = UUID.randomUUID().toString();
        this.paciente = paciente;
        this.profesional = profesional;
        this.texto = texto;
        this.peso = peso;
        this.creadaEn = creadaEn;
    }

    public Instant getEditableHasta() {
        return creadaEn.plus(VENTANA_DE_EDICION);
    }

    public void editar(String profesionalId, String texto, double peso, Instant ahora) {
        if (!profesional.getId().equals(profesionalId)) {
            throw new OperacionProhibidaException("Solo puede editar la evolución el profesional que la cargó");
        }
        if (ahora.isAfter(getEditableHasta())) {
            throw new ReglaDeNegocioException("La evolución es inmutable: pasaron más de 30 minutos");
        }
        validarPeso(peso);
        this.texto = texto;
        this.peso = peso;
    }

    private static void validarPeso(double peso) {
        if (!(peso > 0 && peso <= 700)) {
            throw new ReglaDeNegocioException("El peso debe ser mayor a 0 y menor o igual a 700 kg");
        }
    }
}
