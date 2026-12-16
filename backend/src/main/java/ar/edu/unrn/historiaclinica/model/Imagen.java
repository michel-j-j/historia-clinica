package ar.edu.unrn.historiaclinica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Document("imagenes")
@Getter
@NoArgsConstructor
public class Imagen {
    @Id
    private String id;
    @DocumentReference
    private Paciente paciente;
    @DocumentReference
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
