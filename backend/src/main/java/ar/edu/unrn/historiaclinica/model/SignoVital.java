package ar.edu.unrn.historiaclinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "signo_vital", indexes = @Index(columnList = "paciente_id,fecha"))
@Getter
@NoArgsConstructor
public class SignoVital {
    @Id
    private String id;
    @Column(name = "paciente_id", nullable = false)
    private String pacienteId;
    private Instant fecha;
    private int frecuenciaCardiaca;
    private int presionSistolica;
    private int presionDiastolica;
    private int saturacion;
    private double temperatura;

    public SignoVital(String pacienteId, Instant fecha, int frecuenciaCardiaca, int presionSistolica,
                      int presionDiastolica, int saturacion, double temperatura) {
        this.id = UUID.randomUUID().toString();
        this.pacienteId = pacienteId;
        this.fecha = fecha;
        this.frecuenciaCardiaca = frecuenciaCardiaca;
        this.presionSistolica = presionSistolica;
        this.presionDiastolica = presionDiastolica;
        this.saturacion = saturacion;
        this.temperatura = temperatura;
    }
}
