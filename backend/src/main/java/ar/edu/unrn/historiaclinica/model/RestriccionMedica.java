package ar.edu.unrn.historiaclinica.model;

import org.springframework.data.mongodb.core.mapping.DocumentReference;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Getter
@NoArgsConstructor
public class RestriccionMedica {
    private String tipo;
    private String descripcion;
    private Instant fecha;
    @DocumentReference
    private Profesional profesional;

    public RestriccionMedica(String tipo, String descripcion, Instant fecha, Profesional profesional) {
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.profesional = profesional;
    }
}
