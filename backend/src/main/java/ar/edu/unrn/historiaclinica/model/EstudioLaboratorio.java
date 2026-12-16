package ar.edu.unrn.historiaclinica.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "laboratorio")
@Getter
@NoArgsConstructor
public class EstudioLaboratorio {
    @Id
    private String id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Paciente paciente;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Profesional profesional;
    private String nombre;
    private Instant fecha;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "resultado_laboratorio", joinColumns = @JoinColumn(name = "laboratorio_id"))
    @OrderColumn(name = "orden")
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
