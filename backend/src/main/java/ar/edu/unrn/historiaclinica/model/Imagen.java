package ar.edu.unrn.historiaclinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "imagen")
@Getter
@NoArgsConstructor
public class Imagen {
    @Id
    private String id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Paciente paciente;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Profesional profesional;
    private String descripcion;
    private String contentType;
    private String archivoId;
    private Instant fecha;

    public Imagen(Paciente paciente, Profesional profesional, String descripcion,
                  String contentType, String archivoId, Instant fecha) {
        this.id = UUID.randomUUID().toString();
        this.paciente = paciente;
        this.profesional = profesional;
        this.descripcion = descripcion;
        this.contentType = contentType;
        this.archivoId = archivoId;
        this.fecha = fecha;
    }
}
