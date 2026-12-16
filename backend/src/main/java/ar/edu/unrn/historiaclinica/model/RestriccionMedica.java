package ar.edu.unrn.historiaclinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Embeddable
@Getter
@NoArgsConstructor
public class RestriccionMedica {
    private String tipo;
    @Column(length = 1000)
    private String descripcion;
    private Instant fecha;
    @ManyToOne(fetch = FetchType.EAGER)
    private Profesional profesional;

    public RestriccionMedica(String tipo, String descripcion, Instant fecha, Profesional profesional) {
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.profesional = profesional;
    }
}
