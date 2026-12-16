package ar.edu.unrn.historiaclinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "evolucion")
@Getter
@NoArgsConstructor
public class Evolucion {
    public static final Duration VENTANA_DE_EDICION = Duration.ofMinutes(30);

    @Id
    private String id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Paciente paciente;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Profesional profesional;
    @Column(length = 5000, nullable = false)
    private String texto;
    @Column(nullable = false)
    private double peso;
    @Column(nullable = false)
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
