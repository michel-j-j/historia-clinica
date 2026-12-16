package ar.edu.unrn.historiaclinica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Persistable;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.TimeSeries;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Document("signosVitales")
@TimeSeries(timeField = "fecha", metaField = "pacienteId")
@Getter
@NoArgsConstructor
public class SignoVital implements Persistable<String> {
    @Id
    private String id;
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

    /**
     * Una medición nunca se modifica. Indicar que siempre es nueva hace que save() haga un insert:
     * por defecto, con el id ya asignado haría un upsert, que las time series collections no soportan.
     */
    @Override
    public boolean isNew() {
        return true;
    }
}
