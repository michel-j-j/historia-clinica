package ar.edu.unrn.historiaclinica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Document("laboratorios")
@Getter
@NoArgsConstructor
public class EstudioLaboratorio {
    @Id
    private String id;
    @DocumentReference
    private Paciente paciente;
    @DocumentReference
    private Profesional profesional;
    private String nombre;
    private Instant fecha;

    private List<ResultadoLaboratorio> resultados = new ArrayList<>();

    public EstudioLaboratorio(Paciente paciente, Profesional profesional, String nombre,
                              List<ResultadoLaboratorio> resultados, Instant fecha) {
        this.id = UUID.randomUUID().toString();
        this.paciente = paciente;
        this.profesional = profesional;
        this.nombre = nombre;
        this.resultados = new ArrayList<>(resultados);
        this.fecha = fecha;
    }
}
